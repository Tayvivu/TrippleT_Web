(function () {
    'use strict';

    // Mở/đóng sidebar trên mobile
    var shell = document.querySelector('[data-admin-shell]');
    function setNav(open) {
        if (!shell) return;
        shell.classList.toggle('is-nav-open', open);
        var t = document.querySelector('[data-admin-nav-toggle]');
        if (t) t.setAttribute('aria-expanded', String(open));
    }
    document.addEventListener('click', function (e) {
        if (e.target.closest('[data-admin-nav-toggle]')) {
            setNav(!shell.classList.contains('is-nav-open'));
        } else if (e.target.closest('[data-admin-overlay]')) {
            setNav(false);
        }
    });
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') setNav(false);
    });

    // Hỏi xác nhận trước khi gửi form xóa
    document.addEventListener('submit', function (e) {
        var msg = e.target && e.target.getAttribute && e.target.getAttribute('data-confirm');
        if (msg && !window.confirm(msg)) e.preventDefault();
    });

    // Lọc nhanh các dòng của bảng theo chữ người dùng gõ
    document.querySelectorAll('input[data-table-filter]').forEach(function (input) {
        var table = document.querySelector(input.getAttribute('data-table-filter'));
        if (!table) return;
        input.addEventListener('input', function () {
            var q = input.value.trim().toLowerCase();
            table.querySelectorAll('tbody tr').forEach(function (row) {
                row.hidden = q !== '' && row.textContent.toLowerCase().indexOf(q) === -1;
            });
        });
    });

    // Xem trước ảnh sản phẩm vừa chọn
    document.querySelectorAll('input[data-image-input]').forEach(function (input) {
        input.addEventListener('change', function () {
            var box = document.querySelector(input.getAttribute('data-image-input'));
            var file = input.files && input.files[0];
            if (!box || !file || file.type.indexOf('image/') !== 0) return;
            var img = box.querySelector('img');
            if (!img) { img = document.createElement('img'); img.className = 'product-img'; box.appendChild(img); }
            img.src = URL.createObjectURL(file);
        });
    });
})();
