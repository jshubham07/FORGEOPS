(() => {
    let csrf;
    async function getCsrf() {
        if (csrf) return csrf;
        const response = await fetch('/api/auth/csrf', { credentials: 'same-origin' });
        if (!response.ok) throw new Error('Could not prepare a secure request. Refresh and try again.');
        csrf = await response.json();
        return csrf;
    }
    async function api(path, options = {}) {
        const method = (options.method || 'GET').toUpperCase();
        const headers = { Accept: 'application/json', ...(options.headers || {}) };
        if (options.body !== undefined) headers['Content-Type'] = 'application/json';
        if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
            const token = await getCsrf();
            headers[token.headerName] = token.token;
        }
        const response = await fetch(path, { ...options, method, headers, credentials: 'same-origin' });
        if (response.status === 204) return null;
        const data = await response.json().catch(() => ({}));
        if (!response.ok) throw new Error(data.message || data.detail || `Request failed (${response.status}).`);
        return data;
    }
    function showMessage(element, message, success = false) {
        if (!element) return;
        element.textContent = message || '';
        element.classList.toggle('success-text', success);
        element.classList.toggle('error-text', !success);
    }
    function rolePath(role) {
        return ({ ADMIN: '/admin/dashboard', MAINTENANCE_MANAGER: '/manager/dashboard', TECHNICIAN: '/technician/dashboard' })[role] || '/login';
    }
    function setNavigationOpen(open) {
        document.body.classList.toggle('nav-open', open);
        const toggle = document.querySelector('[data-menu-toggle]');
        if (toggle) {
            toggle.setAttribute('aria-expanded', String(open));
            toggle.setAttribute('aria-label', open ? 'Close navigation' : 'Open navigation');
        }
    }
    async function logout() {
        try { await api('/api/auth/logout', { method: 'POST' }); } finally { window.location.assign('/login'); }
    }
    document.addEventListener('click', event => {
        if (event.target.closest('[data-logout]')) logout();
        if (event.target.closest('[data-menu-toggle]')) {
            setNavigationOpen(!document.body.classList.contains('nav-open'));
            return;
        }
        if (event.target.closest('#appSidebar a') || (event.target === document.body && document.body.classList.contains('nav-open'))) setNavigationOpen(false);
        const toggle = event.target.closest('[data-password-toggle]');
        if (toggle) {
            const input = document.getElementById(toggle.dataset.passwordToggle);
            if (!input) return;
            const showing = input.type === 'password';
            input.type = showing ? 'text' : 'password';
            toggle.setAttribute('aria-pressed', String(showing));
            toggle.setAttribute('aria-label', showing ? 'Hide password' : 'Show password');
            input.focus();
        }
    });
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape' && document.body.classList.contains('nav-open')) setNavigationOpen(false);
    });
    window.forgeops = { api, getCsrf, showMessage, rolePath, logout };
})();
