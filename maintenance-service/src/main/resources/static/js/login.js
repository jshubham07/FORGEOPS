document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('loginForm');
    if (!form) return;
    form.addEventListener('submit', async event => {
        event.preventDefault();
        const message = document.getElementById('loginMessage');
        const button = form.querySelector('button[type=submit]');
        button.disabled = true;
        try {
            const result = await forgeops.api('/api/auth/login', { method: 'POST', body: JSON.stringify({
                email: form.email.value.trim(), password: form.password.value
            }) });
            window.location.assign(forgeops.rolePath(result.role));
        } catch (error) {
            forgeops.showMessage(message, error.message);
        } finally { button.disabled = false; }
    });
});
