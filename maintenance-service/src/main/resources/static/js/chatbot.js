(() => {
    const panel = document.getElementById('chatbotPanel');
    const launcher = document.getElementById('chatbotLauncher');
    const messages = document.getElementById('chatbotMessages');
    const form = document.getElementById('chatbotForm');
    const input = document.getElementById('chatbotInput');
    const send = document.getElementById('chatbotSend');
    if (!panel || !launcher || !messages || !form || !input || !send || !window.forgeops) return;

    function fallbackUuid() {
        return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, character => {
            const random = Math.floor(Math.random() * 16);
            return (character === 'x' ? random : (random & 0x3) | 0x8).toString(16);
        });
    }

    const conversationId = window.crypto && typeof window.crypto.randomUUID === 'function'
        ? window.crypto.randomUUID()
        : fallbackUuid();
    let waiting = false;

    function setOpen(open) {
        panel.hidden = !open;
        launcher.setAttribute('aria-expanded', String(open));
        launcher.setAttribute('aria-label', open ? 'Minimize FORGEOPS assistant' : 'Open FORGEOPS assistant');
        if (open) input.focus();
    }

    function addMessage(kind, text, time = new Date()) {
        const article = document.createElement('article');
        article.className = `chatbot-message chatbot-message--${kind}`;
        const body = document.createElement('p');
        body.className = 'chatbot-message-body';
        body.textContent = text;
        const timestamp = document.createElement('time');
        timestamp.dateTime = time instanceof Date ? time.toISOString() : String(time);
        const parsed = new Date(time);
        timestamp.textContent = new Intl.DateTimeFormat(undefined, { hour: 'numeric', minute: '2-digit' }).format(parsed);
        article.append(body, timestamp);
        messages.append(article);
        messages.scrollTop = messages.scrollHeight;
        return article;
    }

    function addTypingIndicator() {
        const indicator = document.createElement('div');
        indicator.className = 'chatbot-typing';
        indicator.setAttribute('role', 'status');
        indicator.setAttribute('aria-label', 'FORGEOPS Assistant is responding');
        indicator.innerHTML = '<span></span><span></span><span></span>';
        messages.append(indicator);
        messages.scrollTop = messages.scrollHeight;
        return indicator;
    }

    async function sendMessage(rawMessage) {
        const message = rawMessage.trim();
        if (!message || waiting) return;
        addMessage('user', message);
        input.value = '';
        waiting = true;
        send.disabled = true;
        const typing = addTypingIndicator();
        try {
            const result = await window.forgeops.api('/api/chat/message', {
                method: 'POST',
                body: JSON.stringify({ conversationId, message })
            });
            addMessage('assistant', result.reply, result.timestamp || new Date());
        } catch (error) {
            addMessage('error', error.message || 'The assistant could not answer right now. Please try again.');
        } finally {
            typing.remove();
            waiting = false;
            send.disabled = false;
            input.focus();
        }
    }

    launcher.addEventListener('click', () => setOpen(panel.hidden));
    document.getElementById('chatbotClose').addEventListener('click', () => setOpen(false));
    form.addEventListener('submit', event => {
        event.preventDefault();
        sendMessage(input.value);
    });
    input.addEventListener('keydown', event => {
        if (event.key === 'Enter' && !event.shiftKey) {
            event.preventDefault();
            form.requestSubmit();
        }
    });
    document.getElementById('chatbotClear').addEventListener('click', async () => {
        if (!window.confirm('Clear this conversation? This will remove its follow-up context.')) return;
        try {
            await window.forgeops.api(`/api/chat/conversation/${encodeURIComponent(conversationId)}`, { method: 'DELETE' });
            messages.querySelectorAll('.chatbot-message, .chatbot-typing').forEach(node => node.remove());
        } catch (error) {
            addMessage('error', error.message || 'The conversation could not be cleared. Please try again.');
        }
    });
    document.querySelectorAll('[data-chat-suggestion]').forEach(button => {
        button.addEventListener('click', () => sendMessage(button.dataset.chatSuggestion || ''));
    });
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape' && !panel.hidden) setOpen(false);
    });
})();
