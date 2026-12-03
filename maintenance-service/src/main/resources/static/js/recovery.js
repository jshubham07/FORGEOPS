document.addEventListener('DOMContentLoaded', () => {
    const message = document.getElementById('recoveryMessage');
    let resetToken = null;
    const email = () => document.getElementById('email').value.trim();
    document.getElementById('recoveryForm').addEventListener('submit', async event => {
        event.preventDefault();
        try {
            await forgeops.api('/api/auth/password/recovery', { method: 'POST', body: JSON.stringify({ email: email() }) });
            document.getElementById('verifySection').classList.remove('hidden');
            forgeops.showMessage(message, 'If the account can receive recovery email, a code will arrive shortly.', true);
        } catch (error) { forgeops.showMessage(message, error.message); }
    });
    document.getElementById('verifyButton').addEventListener('click', async () => {
        try {
            const result = await forgeops.api('/api/auth/password/verify-otp', { method: 'POST', body: JSON.stringify({ email: email(), otp: document.getElementById('otp').value.trim() }) });
            if (!result.verified || !result.resetToken) throw new Error('That code is invalid or expired.');
            resetToken = result.resetToken;
            document.getElementById('resetSection').classList.remove('hidden');
            forgeops.showMessage(message, 'Code verified. Choose a new password.', true);
        } catch (error) { forgeops.showMessage(message, error.message); }
    });
    document.getElementById('resetSection').addEventListener('submit', async event => {
        event.preventDefault();
        const password = document.getElementById('newPassword').value;
        if (password !== document.getElementById('confirmPassword').value) return forgeops.showMessage(message, 'The passwords do not match.');
        try {
            await forgeops.api('/api/auth/password/reset', { method: 'POST', body: JSON.stringify({ email: email(), resetToken, newPassword: password }) });
            forgeops.showMessage(message, 'Password saved. You can sign in now.', true);
            setTimeout(() => window.location.assign('/login'), 1200);
        } catch (error) { forgeops.showMessage(message, error.message); }
    });
});
