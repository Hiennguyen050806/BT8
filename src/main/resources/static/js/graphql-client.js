const GRAPHQL_ENDPOINT = '/graphql';

/**
 * Execute a GraphQL Query or Mutation via jQuery AJAX.
 * @param {string} query - GraphQL query/mutation string
 * @param {object} variables - GraphQL variables object
 * @returns {Promise<object>} resolves with response.data
 */
function graphqlRequest(query, variables = {}) {
    return new Promise((resolve, reject) => {
        $.ajax({
            url: GRAPHQL_ENDPOINT,
            type: 'POST',
            contentType: 'application/json; charset=utf-8',
            dataType: 'json',
            data: JSON.stringify({ query, variables }),
            success: function (response) {
                if (response.errors && response.errors.length > 0) {
                    const msg = response.errors.map(e => e.message).join('; ');
                    reject(new Error(msg));
                } else {
                    resolve(response.data);
                }
            },
            error: function (xhr) {
                let msg = 'Lỗi kết nối GraphQL API';
                if (xhr.responseJSON && xhr.responseJSON.errors) {
                    msg = xhr.responseJSON.errors.map(e => e.message).join('; ');
                }
                reject(new Error(msg));
            }
        });
    });
}

/**
 * Upload an image file to /api/upload via AJAX multipart/form-data.
 * @param {File} file
 * @returns {Promise<string>} resolves with stored URL (/images/...)
 */
function uploadImageFile(file) {
    return new Promise((resolve, reject) => {
        const formData = new FormData();
        formData.append('file', file);
        $.ajax({
            url: '/api/upload',
            type: 'POST',
            data: formData,
            contentType: false,
            processData: false,
            success: function (res) {
                resolve(res.url);
            },
            error: function () {
                reject(new Error('Không thể tải ảnh lên máy chủ'));
            }
        });
    });
}

function formatVND(amount) {
    if (amount === null || amount === undefined || isNaN(amount)) return '0 ₫';
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);
}

function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function resolveImageUrl(img) {
    if (!img || img.trim() === '') {
        return 'https://placehold.co/400x300/e2e8f0/475569?text=No+Image';
    }
    if (img.startsWith('http://') || img.startsWith('https://') || img.startsWith('/')) {
        return img;
    }
    return '/images/' + img;
}

function renderIconHtml(icon) {
    if (!icon || icon.trim() === '') {
        return '<span class="icon-box"><i class="fa-solid fa-folder"></i></span>';
    }
    if (icon.startsWith('http://') || icon.startsWith('https://') || icon.startsWith('/')) {
        return `<img src="${escapeHtml(icon)}" class="thumb-img" alt="icon">`;
    }
    if (icon.includes('fa-')) {
        return `<span class="icon-box"><i class="${escapeHtml(icon)}"></i></span>`;
    }
    return `<img src="/images/${escapeHtml(icon)}" class="thumb-img" alt="icon" onerror="this.outerHTML='<span class=icon-box><i class=fa-solid\\ fa-folder></i></span>'">`;
}

function showToast(message, type = 'success') {
    const bgClass = type === 'error' ? 'text-bg-danger' : 'text-bg-success';
    const icon = type === 'error' ? 'fa-circle-exclamation' : 'fa-circle-check';
    const toastId = 'toast_' + Date.now();
    const html = `
        <div id="${toastId}" class="toast align-items-center ${bgClass} border-0" role="alert">
            <div class="d-flex">
                <div class="toast-body">
                    <i class="fa-solid ${icon} me-2"></i>${escapeHtml(message)}
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        </div>`;
    $('#toastContainer').append(html);
    const el = document.getElementById(toastId);
    const toast = new bootstrap.Toast(el, { delay: 3000 });
    toast.show();
    el.addEventListener('hidden.bs.toast', () => el.remove());
}

function renderPagination($ul, pageData, onPageClick) {
    $ul.empty();
    const totalPages = pageData.totalPages || 0;
    const current = pageData.pageNumber || 0;
    if (totalPages <= 1) return;

    const prevDisabled = current === 0 ? 'disabled' : '';
    $ul.append(`
        <li class="page-item ${prevDisabled}">
            <a class="page-link" href="#" data-page="${current - 1}">&laquo; Trước</a>
        </li>
    `);

    for (let i = 0; i < totalPages; i++) {
        const active = i === current ? 'active' : '';
        $ul.append(`
            <li class="page-item ${active}">
                <a class="page-link" href="#" data-page="${i}">${i + 1}</a>
            </li>
        `);
    }

    const nextDisabled = current >= totalPages - 1 ? 'disabled' : '';
    $ul.append(`
        <li class="page-item ${nextDisabled}">
            <a class="page-link" href="#" data-page="${current + 1}">Sau &raquo;</a>
        </li>
    `);

    $ul.off('click', 'a.page-link').on('click', 'a.page-link', function (e) {
        e.preventDefault();
        const target = parseInt($(this).data('page'), 10);
        if (!isNaN(target) && target >= 0 && target < totalPages && target !== current) {
            onPageClick(target);
        }
    });
}
