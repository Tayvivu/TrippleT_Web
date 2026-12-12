(function () {
    'use strict';

    var DEFAULT_URLS = { add: '/cart/add', update: '/cart/update', remove: '/cart/remove' };
    var QTY_DEBOUNCE_MS = 400;
    var LOW_STOCK = 5;

    function $(sel, root) { return (root || document).querySelector(sel); }
    function $$(sel, root) { return Array.prototype.slice.call((root || document).querySelectorAll(sel)); }

    function meta(name) {
        var el = document.querySelector('meta[name="' + name + '"]');
        return el ? el.getAttribute('content') : null;
    }

    var moneyFmt = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 0 });
    function formatMoney(n) {
        n = Number(n);
        return (isFinite(n) ? moneyFmt.format(n) : '0') + ' đ';
    }

    function clamp(n, min, max) { return Math.min(Math.max(n, min), max); }

    function itemKey(productId, size) { return String(productId) + ':' + String(size || ''); }

    var toastRegion = null;
    function showToast(message, type) {
        if (!message) return;
        if (!toastRegion) {
            toastRegion = document.createElement('div');
            toastRegion.className = 'toast-region';
            toastRegion.setAttribute('role', 'status');
            toastRegion.setAttribute('aria-live', 'polite');
            document.body.appendChild(toastRegion);
        }
        var toast = document.createElement('div');
        toast.className = 'toast' + (type === 'error' ? ' toast--error' : '');
        toast.textContent = message;
        toastRegion.appendChild(toast);
        window.setTimeout(function () {
            if (toast.parentNode) toast.parentNode.removeChild(toast);
        }, type === 'error' ? 6000 : 3500);
    }

    function postJson(url, payload) {
        var headers = {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'X-Requested-With': 'XMLHttpRequest'
        };
        var token = meta('_csrf');
        if (token) headers[meta('_csrf_header') || 'X-CSRF-TOKEN'] = token;

        return fetch(url, {
            method: 'POST',
            headers: headers,
            credentials: 'same-origin',
            body: JSON.stringify(payload)
        }).then(function (res) {
            var isJson = (res.headers.get('content-type') || '').indexOf('application/json') !== -1;
            if (res.status === 403 && !isJson) {
                throw new Error('Your session has expired. Reload the page and try again.');
            }
            if (!isJson) {
                throw new Error('The server returned an invalid response. Reload the page.');
            }
            return res.json().then(function (data) {
                if (!res.ok || data.success === false) {
                    throw new Error(data.message || 'Could not update the cart. Please try again.');
                }
                return data;
            });
        }, function () {
            throw new Error('Could not reach the server. Check your connection and try again.');
        });
    }

    function updateBadge(count) {
        count = Number(count) || 0;
        $$('[data-cart-badge]').forEach(function (el) {
            el.textContent = count > 99 ? '99+' : String(count);
            el.hidden = count === 0;
            el.classList.remove('is-bump');
            void el.offsetWidth;
            if (count > 0) el.classList.add('is-bump');
        });
    }

    function qtyBounds(input) {
        var min = parseInt(input.getAttribute('min'), 10);
        var max = parseInt(input.getAttribute('max'), 10);
        return { min: isNaN(min) ? 1 : min, max: isNaN(max) ? 99 : max };
    }

    function syncStepper(qtyEl) {
        var input = $('[data-qty-input]', qtyEl);
        if (!input) return;
        var b = qtyBounds(input);
        var v = parseInt(input.value, 10) || b.min;
        var dec = $('[data-qty-step="-1"]', qtyEl);
        var inc = $('[data-qty-step="1"]', qtyEl);
        if (dec) dec.disabled = v <= b.min;
        if (inc) inc.disabled = v >= b.max;
    }

    function initAddToCart(form) {
        var urls = {
            add: form.getAttribute('data-add-url') || DEFAULT_URLS.add,
            cart: form.getAttribute('data-cart-url') || '/cart'
        };
        var qtyEl = $('.qty', form);
        var qtyInput = $('[data-qty-input]', form);
        var stockLabel = $('[data-stock-label]', form);
        var sizeError = $('[data-size-error]', form);
        var feedback = $('[data-add-feedback]', form);
        var submitBtn = $('button[type="submit"]', form);
        var submitText = submitBtn ? submitBtn.textContent : '';
        var sizes = $$('input[name="size"]', form);

        function selectedSize() {
            return sizes.filter(function (r) { return r.checked; })[0] || null;
        }

        function showSizeError(msg) {
            if (!sizeError) return;
            sizeError.textContent = msg || '';
            sizeError.hidden = !msg;
        }

        function onSizeChange() {
            var r = selectedSize();
            showSizeError('');
            if (feedback) feedback.hidden = true;
            if (!r) return;
            var stock = parseInt(r.getAttribute('data-stock'), 10) || 0;
            if (stockLabel) {
                stockLabel.classList.toggle('is-low', stock > 0 && stock <= LOW_STOCK);
                stockLabel.classList.toggle('is-out', stock <= 0);
                stockLabel.textContent = stock <= 0
                    ? 'Size ' + r.value + ' is out of stock'
                    : (stock <= LOW_STOCK ? 'Only ' + stock + ' left in size ' + r.value
                                          : stock + ' in stock for size ' + r.value);
            }
            if (qtyInput) {
                qtyInput.setAttribute('max', String(Math.max(stock, 1)));
                qtyInput.value = clamp(parseInt(qtyInput.value, 10) || 1, 1, Math.max(stock, 1));
                if (qtyEl) syncStepper(qtyEl);
            }
        }

        sizes.forEach(function (r) { r.addEventListener('change', onSizeChange); });
        if (qtyEl) syncStepper(qtyEl);

        form.addEventListener('submit', function (e) {
            e.preventDefault();
            var buyNow = e.submitter && e.submitter.hasAttribute('data-buy-now');
            var r = selectedSize();
            if (!r) {
                showSizeError('Select a size before adding to cart.');
                if (sizes[0]) sizes[0].focus();
                return;
            }
            var stock = parseInt(r.getAttribute('data-stock'), 10) || 0;
            var qty = parseInt(qtyInput ? qtyInput.value : '1', 10);
            if (isNaN(qty) || qty < 1) qty = 1;
            if (stock > 0 && qty > stock) {
                showSizeError('Only ' + stock + ' left in size ' + r.value + '.');
                return;
            }

            var productId = $('input[name="productId"]', form).value;
            submitBtn.disabled = true;
            submitBtn.textContent = 'Adding...';

            postJson(urls.add, { productId: Number(productId), size: r.value, quantity: qty })
                .then(function (data) {
                    updateBadge(data.cartCount);
                    if (buyNow) { window.location.assign(urls.cart); return; }
                    showToast(data.message || 'Added to cart.');
                    if (feedback) {
                        feedback.hidden = false;
                        feedback.textContent = 'Added ' + qty + ' × size ' + r.value + ' to your cart. ';
                        var link = document.createElement('a');
                        link.href = urls.cart;
                        link.textContent = 'View cart';
                        feedback.appendChild(link);
                    }
                })
                .catch(function (err) { showToast(err.message, 'error'); })
                .then(function () {
                    submitBtn.disabled = false;
                    submitBtn.textContent = submitText;
                });
        });
    }

    var cartRoot = null;
    var urlsCart = DEFAULT_URLS;
    var requestSeq = 0;
    var appliedSeq = 0;
    var timers = {};

    function setText(sel, text) {
        $$(sel, cartRoot).forEach(function (el) { el.textContent = text; });
    }

    function applyCartState(data) {
        updateBadge(data.cartCount);
        if (!cartRoot) return;

        var items = data.items || [];
        var byKey = {};
        items.forEach(function (it) { byKey[itemKey(it.productId, it.size)] = it; });

        var removedFocusTarget = null;
        $$('[data-cart-item]', cartRoot).forEach(function (row) {
            var it = byKey[itemKey(row.getAttribute('data-product-id'), row.getAttribute('data-size'))];
            if (!it) {
                if (row.contains(document.activeElement)) removedFocusTarget = $('[data-cart-heading]', cartRoot);
                row.parentNode.removeChild(row);
                return;
            }
            var input = $('[data-qty-input]', row);
            if (input) {
                if (it.stock != null) input.setAttribute('max', String(Math.max(it.stock, 1)));
                input.value = it.quantity;
                input.setAttribute('data-confirmed', String(it.quantity));
            }
            var lineEl = $('[data-line-total]', row);
            if (lineEl) lineEl.textContent = formatMoney(it.lineTotal);
            var qtyEl = $('.qty', row);
            if (qtyEl) syncStepper(qtyEl);
        });

        setText('[data-cart-subtotal]', formatMoney(data.subtotal));
        setText('[data-cart-delivery]', formatMoney(data.deliveryFee));
        setText('[data-cart-total]', formatMoney(data.total));
        setText('[data-cart-count-text]', (data.cartCount || 0) + ' items');

        var empty = items.length === 0;
        $$('[data-cart-filled]', cartRoot).forEach(function (el) { el.hidden = empty; });
        $$('[data-cart-empty]', cartRoot).forEach(function (el) { el.hidden = !empty; });

        if (removedFocusTarget) removedFocusTarget.focus();
    }

    function setBusy(row, busy) {
        row.classList.toggle('is-busy', busy);
        row.setAttribute('aria-busy', String(busy));
    }

    function cartRequest(row, url, payload, onFailRevert) {
        var seq = ++requestSeq;
        setBusy(row, true);
        return postJson(url, payload)
            .then(function (data) {
                if (seq >= appliedSeq) {
                    appliedSeq = seq;
                    applyCartState(data);
                }
                if (data.message) showToast(data.message);
            })
            .catch(function (err) {
                showToast(err.message, 'error');
                if (onFailRevert) onFailRevert();
            })
            .then(function () { setBusy(row, false); });
    }

    function sendQuantity(row) {
        var input = $('[data-qty-input]', row);
        var b = qtyBounds(input);
        var confirmed = parseInt(input.getAttribute('data-confirmed'), 10) || b.min;
        var qty = parseInt(input.value, 10);
        if (isNaN(qty)) { input.value = confirmed; return; }
        qty = clamp(qty, b.min, b.max);
        input.value = qty;
        syncStepper($('.qty', row));
        if (qty === confirmed) return;

        cartRequest(row, urlsCart.update, {
            productId: Number(row.getAttribute('data-product-id')),
            size: row.getAttribute('data-size'),
            quantity: qty
        }, function () {
            input.value = confirmed;
            syncStepper($('.qty', row));
        });
    }

    function scheduleQuantity(row) {
        var key = itemKey(row.getAttribute('data-product-id'), row.getAttribute('data-size'));
        window.clearTimeout(timers[key]);
        timers[key] = window.setTimeout(function () { sendQuantity(row); }, QTY_DEBOUNCE_MS);
    }

    function removeItem(row) {
        cartRequest(row, urlsCart.remove, {
            productId: Number(row.getAttribute('data-product-id')),
            size: row.getAttribute('data-size')
        });
    }

    function initCart(root) {
        cartRoot = root;
        urlsCart = {
            add: DEFAULT_URLS.add,
            update: root.getAttribute('data-update-url') || DEFAULT_URLS.update,
            remove: root.getAttribute('data-remove-url') || DEFAULT_URLS.remove
        };
        $$('[data-cart-item] .qty', root).forEach(syncStepper);
        $$('[data-cart-item] [data-qty-input]', root).forEach(function (i) {
            i.setAttribute('data-confirmed', i.value);
        });

        root.addEventListener('click', function (e) {
            var remove = e.target.closest('[data-cart-remove]');
            if (remove) {
                e.preventDefault();
                removeItem(remove.closest('[data-cart-item]'));
            }
        });
        root.addEventListener('change', function (e) {
            if (e.target.matches('[data-qty-input]')) scheduleQuantity(e.target.closest('[data-cart-item]'));
        });
        root.addEventListener('click', function (e) {
            var btn = e.target.closest('[data-qty-step]');
            var row = btn && btn.closest('[data-cart-item]');
            if (!row) return;
            var input = $('[data-qty-input]', row);
            var b = qtyBounds(input);
            input.value = clamp((parseInt(input.value, 10) || b.min) + parseInt(btn.getAttribute('data-qty-step'), 10), b.min, b.max);
            syncStepper($('.qty', row));
            scheduleQuantity(row);
        });
    }

    function initSubmitOnce(form) {
        var btn = $('button[type="submit"]', form);
        if (!btn) return;
        var label = btn.textContent;
        form.addEventListener('submit', function (e) {
            if (e.defaultPrevented) return;
            if (!form.checkValidity()) return;
            window.setTimeout(function () {
                btn.disabled = true;
                btn.textContent = form.getAttribute('data-loading-text') || 'Processing...';
            }, 0);
        });
        window.addEventListener('pageshow', function (e) {
            if (e.persisted) { btn.disabled = false; btn.textContent = label; }
        });
    }

    function boot() {
        document.addEventListener('click', function (e) {
            var btn = e.target.closest('[data-qty-step]');
            if (!btn || btn.closest('[data-cart-item]')) return;
            var qtyEl = btn.closest('.qty');
            var input = qtyEl && $('[data-qty-input]', qtyEl);
            if (!input) return;
            var b = qtyBounds(input);
            input.value = clamp((parseInt(input.value, 10) || b.min) + parseInt(btn.getAttribute('data-qty-step'), 10), b.min, b.max);
            syncStepper(qtyEl);
        });
        document.addEventListener('change', function (e) {
            if (!e.target.matches('[data-qty-input]') || e.target.closest('[data-cart-item]')) return;
            var b = qtyBounds(e.target);
            e.target.value = clamp(parseInt(e.target.value, 10) || b.min, b.min, b.max);
            syncStepper(e.target.closest('.qty'));
        });

        $$('form[data-add-to-cart]').forEach(initAddToCart);
        $$('form[data-submit-once]').forEach(initSubmitOnce);
        var cart = $('[data-cart-root]');
        if (cart) initCart(cart);
    }

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', boot);
    else boot();

    window.TripleTCart = { formatMoney: formatMoney, updateBadge: updateBadge };
})();
