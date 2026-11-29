(function () {
    'use strict';
    var header = document.querySelector('[data-site-header]');
    var toggle = document.querySelector('[data-nav-toggle]');

    function setOpen(open) {
        if (!header || !toggle) return;
        header.classList.toggle('is-open', open);
        toggle.setAttribute('aria-expanded', String(open));
        toggle.setAttribute('aria-label', open ? 'Close menu' : 'Open menu');
    }

    if (toggle) {
        toggle.addEventListener('click', function () {
            setOpen(!header.classList.contains('is-open'));
        });
        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape' && header.classList.contains('is-open')) {
                setOpen(false);
                toggle.focus();
            }
        });
        window.matchMedia('(min-width: 769px)').addEventListener('change', function (e) {
            if (e.matches) setOpen(false);
        });
    }
    document.addEventListener('change', function (e) {
        var el = e.target;
        if (el && el.matches && el.matches('[data-autosubmit]') && el.form) {
            el.form.submit();
        }
    });
})();
