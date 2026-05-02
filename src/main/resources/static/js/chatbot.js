document.addEventListener('DOMContentLoaded', function() {
    const chatbotToggle = document.getElementById('chatbot-toggle');
    const chatbotWindow = document.getElementById('chatbot-window');
    const closeChat = document.getElementById('close-chat');
    const chatInput = document.getElementById('chat-input');
    const sendChat = document.getElementById('send-chat');
    const chatMessages = document.getElementById('chat-messages');

    const botResponses = {
        "hello": "Hi there! I'm your NexHire Assistant. How can I help you explore the portal?",
        "hi": "Hello! Need help finding jobs or managing candidates?",
        "apply": "To apply for a job, go to 'Browse Jobs', click on a job that interests you, and hit the 'Apply Now' button. Make sure your resume is uploaded!",
        "job": "You can find all active listings in the 'Browse Jobs' section. Use filters like 'Remote' or 'Internship' to narrow your search.",
        "remote": "Yes! Click on 'Browse Jobs' and use the 'Remote' filter to find work-from-home opportunities.",
        "resume": "You can upload your resume in 'My Profile'. Once uploaded, our AI will automatically analyze it to calculate your Match Score for jobs.",
        "score": "The Match Score compares your resume and skills with the job requirements. A higher score means a better fit!",
        "talent pool": "The Talent Pool is for employers to browse all registered students. You can search by skills or name to find the perfect candidate.",
        "employer": "Employers can post jobs, manage applicants, and access the Talent Pool. Use the 'Post New Job' button on your dashboard to start hiring.",
        "password": "You can change your password in the 'Change Password' section of your sidebar menu.",
        "admin": "The Admin panel allows platform managers to manage users, jobs, and view the global activity log.",
        "otp": "2FA (One-Time Password) is active for students to ensure account security. You'll receive a code in your email during login.",
        "contact": "You can reach out to our support team at support@nexhire.com for further assistance.",
        "help": "I can help you with: \n1. How to apply for jobs\n2. Uploading resumes\n3. Understanding Match Scores\n4. Employer Talent Pool access\n5. Account security (2FA)",
        "default": "That's a great question! I'm still learning, but you can find most features in your sidebar menu. Try asking about 'jobs', 'resume', or 'talent pool'."
    };

    chatbotToggle.addEventListener('click', () => {
        const isVisible = chatbotWindow.style.display === 'flex';
        chatbotWindow.style.display = isVisible ? 'none' : 'flex';
    });

    closeChat.addEventListener('click', () => {
        chatbotWindow.style.display = 'none';
        // Optional: Set a session flag so it doesn't auto-open again in the same session
        sessionStorage.setItem('chat_closed', 'true');
    });

    // AUTO-OPEN logic for Home Page
    const currentPath = window.location.pathname;
    
    // Auto-open if we are on the Home Page (root or /home)
    if (currentPath === '/' || currentPath === '/home' || currentPath.endsWith('8081/')) {
        setTimeout(() => {
            chatbotWindow.style.display = 'flex';
        }, 1000); // 1 second delay
    }

    function addMessage(text, sender) {
        const messageDiv = document.createElement('div');
        messageDiv.classList.add('message', sender);
        messageDiv.innerText = text;
        chatMessages.appendChild(messageDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    function getBotResponse(input) {
        const query = input.toLowerCase();
        for (let key in botResponses) {
            if (query.includes(key)) {
                return botResponses[key];
            }
        }
        return botResponses["default"];
    }

    function handleSend() {
        const text = chatInput.value.trim();
        if (text === "") return;

        addMessage(text, 'user');
        chatInput.value = "";

        // Simulate bot typing
        setTimeout(() => {
            const response = getBotResponse(text);
            addMessage(response, 'bot');
        }, 600);
    }

    // Expose to window so onclick in footer works
    window.handleSend = handleSend;
    window.chatInput = chatInput;

    sendChat.addEventListener('click', handleSend);
    chatInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') handleSend();
    });
});
