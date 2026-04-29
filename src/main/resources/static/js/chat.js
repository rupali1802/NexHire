// Real-Time Chat using STOMP and SockJS
let stompClient = null;
let currentChatRecipient = null;

function connectChat(userEmail) {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    stompClient.debug = null; // Disable debug logs

    stompClient.connect({}, function (frame) {
        console.log('Connected to Chat');
        // Subscribe to user's private message queue
        stompClient.subscribe('/user/queue/messages', function (message) {
            const msg = JSON.parse(message.body);
            displayMessage(msg, 'received');
        });
    });
}

function openChat(recipientEmail, recipientName) {
    currentChatRecipient = recipientEmail;
    document.getElementById('chatRecipientName').innerText = recipientName;
    document.getElementById('chatModal').style.display = 'block';
    document.getElementById('chatMessages').innerHTML = ''; // Clear old

    // Fetch history
    fetch('/api/chat/history?recipientEmail=' + encodeURIComponent(recipientEmail))
        .then(res => res.json())
        .then(data => {
            data.forEach(msg => {
                const type = msg.senderEmail === currentChatRecipient ? 'received' : 'sent';
                displayMessage(msg, type);
            });
        });
}

function closeChat() {
    document.getElementById('chatModal').style.display = 'none';
    currentChatRecipient = null;
}

function sendMessage() {
    const input = document.getElementById('chatInput');
    const content = input.value.trim();
    if (content && stompClient && currentChatRecipient) {
        const chatMessage = {
            recipientEmail: currentChatRecipient,
            content: content
        };
        stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(chatMessage));
        
        // Optimistically display the message
        displayMessage({ content: content, timestamp: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}) }, 'sent');
        input.value = '';
    }
}

function displayMessage(msg, type) {
    const chatContainer = document.getElementById('chatMessages');
    const msgDiv = document.createElement('div');
    msgDiv.className = 'chat-msg ' + type;
    msgDiv.innerHTML = `<div class="msg-content">${msg.content}</div><div class="msg-time">${msg.timestamp}</div>`;
    chatContainer.appendChild(msgDiv);
    chatContainer.scrollTop = chatContainer.scrollHeight;
}
