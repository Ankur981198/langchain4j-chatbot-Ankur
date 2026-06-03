const form = document.querySelector("#chat-form");
const messages = document.querySelector("#messages");
const statusEl = document.querySelector("#status");
const temperature = document.querySelector("#temperature");
const temperatureValue = document.querySelector("#temperatureValue");
const toolCalls = document.querySelector("#toolCalls");

temperature.addEventListener("input", () => {
    temperatureValue.textContent = temperature.value;
});

form.addEventListener("submit", async (event) => {
    event.preventDefault();

    const messageInput = document.querySelector("#message");
    const text = messageInput.value.trim();
    if (!text) {
        return;
    }

    appendMessage("user", text);
    messageInput.value = "";
    setStatus("Thinking", false);
    form.querySelector("button").disabled = true;

    try {
        const response = await fetch("/api/chat", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                conversationId: document.querySelector("#conversationId").value,
                message: text,
                temperature: Number(temperature.value),
                maxTokens: Number(document.querySelector("#maxTokens").value),
                simulateFailure: document.querySelector("#simulateFailure").checked
            })
        });
        const payload = await response.json();
        appendMessage("assistant", payload.answer || "No response returned.");
        renderToolCalls(payload.toolCalls || []);
        setStatus(payload.fallback ? "Fallback" : "Ready", payload.fallback);
    } catch (error) {
        appendMessage("assistant", "I am sorry, the chatbot service could not be reached.");
        setStatus("Error", true);
    } finally {
        form.querySelector("button").disabled = false;
        messageInput.focus();
    }
});

function appendMessage(role, text) {
    const article = document.createElement("article");
    article.className = `message ${role}`;
    const bubble = document.createElement("div");
    bubble.className = "bubble";
    bubble.textContent = text;
    article.appendChild(bubble);
    messages.appendChild(article);
    messages.scrollTop = messages.scrollHeight;
}

function renderToolCalls(calls) {
    toolCalls.innerHTML = "";
    if (calls.length === 0) {
        toolCalls.className = "empty";
        toolCalls.textContent = "No tool calls for the latest response.";
        return;
    }

    toolCalls.className = "";
    calls.forEach((call) => {
        const item = document.createElement("div");
        item.className = "tool-call";
        item.innerHTML = `<strong>${escapeHtml(call.toolName)}</strong>Input: ${escapeHtml(call.input)}<br>Output: ${escapeHtml(call.output)}`;
        toolCalls.appendChild(item);
    });
}

function setStatus(text, isError) {
    statusEl.textContent = text;
    statusEl.classList.toggle("error", isError);
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
