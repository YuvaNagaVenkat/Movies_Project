document.addEventListener('DOMContentLoaded', () => {
    // Check if user is already logged in
    const username = localStorage.getItem('username');
    if (username) {
        console.log('User already logged in:', username);
        window.location.href = 'movies.html';
        return;
    }

    document.getElementById('loginForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const usernameInput = document.getElementById('username').value.trim();
        const passwordInput = document.getElementById('password').value;

        if (!usernameInput || !passwordInput) {
            alert('Please fill in all fields');
            return;
        }

        console.log('Attempting login for user:', usernameInput);

        try {
            const url = `http://localhost:8080/api/users/login?username=${encodeURIComponent(usernameInput)}&password=${encodeURIComponent(passwordInput)}`;
            
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (response.ok) {
                const message = await response.text();
                console.log('Server response:', message);
                
                if (message === "login successful") {
                    // Store username (will be used as userId)
                    localStorage.setItem('username', usernameInput);
                    localStorage.setItem('userToken', 'authenticated');
                    
                    console.log('Login successful, stored username:', usernameInput);
                    alert('Login successful!');
                    window.location.href = 'movies.html';
                } else {
                    alert(message);
                }
            } else {
                alert('Login failed. Please check your credentials.');
            }
            
        } catch (error) {
            console.error('Login error:', error);
            alert('Network error. Please check if backend is running.');
        }
    });
});
