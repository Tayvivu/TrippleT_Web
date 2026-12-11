(function () {
    'use strict';

    // Mobile admin sidebar drawer toggle
    var toggle = document.querySelector('[data-admin-toggle]');
    var backdrop = document.querySelector('[data-admin-backdrop]');

    function setAdminNav(open) {
        if (!toggle) return;
        document.body.classList.toggle('admin-nav-open', open);
        toggle.setAttribute('aria-expanded', String(open));
        toggle.setAttribute('aria-label', open ? 'Close navigation' : 'Open navigation');
    }

    if (toggle) {
        toggle.addEventListener('click', function () {
            setAdminNav(!document.body.classList.contains('admin-nav-open'));
        });
        if (backdrop) {
            backdrop.addEventListener('click', function () { setAdminNav(false); });
        }
        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape' && document.body.classList.contains('admin-nav-open')) {
                setAdminNav(false);
                toggle.focus();
            }
        });
        window.matchMedia('(min-width: 769px)').addEventListener('change', function (e) {
            if (e.matches) setAdminNav(false);
        });
    }

    // Confirm prompt for destructive admin actions
    document.addEventListener('submit', function (e) {
        var form = e.target;
        var msg = form && form.getAttribute && form.getAttribute('data-confirm');
        if (msg && !window.confirm(msg)) {
            e.preventDefault();
        }
    });

    // Auto-generate URL slug from Vietnamese/ASCII name when slug is untouched
    function slugify(text) {
        return String(text || '')
            .normalize('NFD')
            .replace(/[\u0300-\u036f]/g, '')
            .replace(/đ/g, 'd').replace(/Đ/g, 'd')
            .toLowerCase()
            .trim()
            .replace(/[^a-z0-9]+/g, '-')
            .replace(/^-+|-+$/g, '');
    }

    document.querySelectorAll('[data-slug-source]').forEach(function (src) {
        var targetId = src.getAttribute('data-slug-source');
        var target = targetId ? document.getElementById(targetId) : null;
        if (!target) return;

        var manuallyEdited = target.value.trim().length > 0;
        target.addEventListener('input', function () {
            manuallyEdited = target.value.trim().length > 0;
        });
        src.addEventListener('input', function () {
            if (!manuallyEdited) {
                target.value = slugify(src.value);
            }
        });
    });

    // Live image preview on product form file input
    document.querySelectorAll('[data-image-input]').forEach(function (input) {
        var previewId = input.getAttribute('data-image-input');
        var img = previewId ? document.getElementById(previewId) : null;
        if (!img) return;
        input.addEventListener('change', function () {
            var file = input.files && input.files[0];
            if (!file) return;
            var reader = new FileReader();
            reader.onload = function (ev) { img.src = ev.target.result; };
            reader.readAsDataURL(file);
        });
    });
})();
