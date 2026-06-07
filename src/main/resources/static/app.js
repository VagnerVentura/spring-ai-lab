document.addEventListener('DOMContentLoaded', () => {
    const chatForm       = document.getElementById('chat-form');
    const userInput      = document.getElementById('user-input');
    const chatContainer  = document.getElementById('chat-container');
    const loadingEl      = document.getElementById('loading-indicator');
    const modelNameEl    = document.getElementById('model-name');
    const tokenUsageEl   = document.getElementById('token-usage');
    const systemStatusEl = document.getElementById('system-status');
    const systemTimeEl   = document.getElementById('system-time');
    const sessionIdEl    = document.getElementById('session-id-display');
    const clearBtn       = document.getElementById('clear-btn');

    let conversationId = crypto.randomUUID();
    sessionIdEl.textContent = conversationId;

    setInterval(() => {
        systemTimeEl.textContent = new Date().toLocaleTimeString('pt-BR');
    }, 1000);

    chatForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const message = userInput.value.trim();
        if (!message) return;

        userInput.value = '';
        addMessage(message, 'user');
        setLoading(true);
        setStatus('THINKING', '#e3b341');

        // Tenta streaming primeiro; cai para bloqueante se falhar
        const aiBubble = createStreamingBubble();

        try {
            const response = await fetch('/api/agent/chat/stream', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ message, conversationId })
            });

            if (!response.ok) throw new Error(`HTTP ${response.status}`);

            const reader  = response.body.getReader();
            const decoder = new TextDecoder();
            let tokens = 0;

            setLoading(false);
            setStatus('STREAMING', '#58a6ff');

            while (true) {
                const { done, value } = await reader.read();
                if (done) break;
                const chunk = decoder.decode(value, { stream: true });
                for (const line of chunk.split('\n')) {
                    if (line.startsWith('data: ')) {
                        appendToken(aiBubble, line.slice(6));
                        tokenUsageEl.textContent = `~${++tokens}`;
                    }
                }
            }

            aiBubble.classList.remove('streaming-cursor');
            modelNameEl.textContent = 'ollama + tools';
            setStatus('ONLINE', '#238636');

        } catch (streamErr) {
            // Fallback bloqueante (útil se o modelo não suportar streaming + tools)
            console.warn('Streaming falhou, usando endpoint bloqueante:', streamErr.message);
            aiBubble.textContent = '';
            aiBubble.classList.remove('streaming-cursor');
            setStatus('THINKING', '#e3b341');

            try {
                const res  = await fetch('/api/agent/chat', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ message, conversationId })
                });
                const data = await res.json();
                aiBubble.textContent     = data.response;
                modelNameEl.textContent  = data.model;
                tokenUsageEl.textContent = data.tokensUsed;
                setStatus('ONLINE', '#238636');
            } catch (err) {
                aiBubble.textContent = 'ERRO: ' + err.message;
                setStatus('ERROR', '#f85149');
            } finally {
                setLoading(false);
            }
        }
    });

    // Preenche o input com a pergunta sugerida ao clicar num chip
    window.suggest = (text) => {
        userInput.value = text;
        userInput.focus();
    };

    clearBtn.addEventListener('click', async () => {
        await fetch(`/api/chat/${conversationId}`, { method: 'DELETE' });
        conversationId = crypto.randomUUID();
        sessionIdEl.textContent = conversationId;
        chatContainer.innerHTML = '';
        addMessage('Memória limpa. Nova sessão iniciada!', 'ai');
        setStatus('READY', '#8b949e');
    });

    function createStreamingBubble() {
        const div    = document.createElement('div');
        div.classList.add('message', 'ai-message');
        const bubble = document.createElement('div');
        bubble.classList.add('bubble', 'streaming-cursor');
        div.appendChild(bubble);
        chatContainer.appendChild(div);
        chatContainer.scrollTop = chatContainer.scrollHeight;
        return bubble;
    }

    function appendToken(bubble, token) {
        bubble.textContent += token;
        chatContainer.scrollTop = chatContainer.scrollHeight;
    }

    function addMessage(text, sender) {
        const div    = document.createElement('div');
        div.classList.add('message', `${sender}-message`);
        const bubble = document.createElement('div');
        bubble.classList.add('bubble');
        const p = document.createElement('p');
        p.textContent = text;
        bubble.appendChild(p);
        div.appendChild(bubble);
        chatContainer.appendChild(div);
        chatContainer.scrollTop = chatContainer.scrollHeight;
    }

    function setLoading(on) {
        loadingEl.style.display = on ? 'block' : 'none';
        userInput.disabled = on;
        document.getElementById('send-btn').disabled = on;
        chatContainer.scrollTop = chatContainer.scrollHeight;
    }

    function setStatus(text, color) {
        systemStatusEl.textContent = text;
        systemStatusEl.style.color = color;
    }
});
