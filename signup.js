document.getElementById('signupForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    const confirmPassword = document.getElementById('confirmPassword').value;

    if (password !== confirmPassword) {
        alert('Passwords do not match');
        return;
    }

    try {
        const url = `http://localhost:8080/api/users/signup?username=${encodeURIComponent(username)}&password=${encodeURIComponent(password)}`;
        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Accept': '*/*'
            },
            credentials: 'include'
        });

        if (response.ok) {
            const message = await response.text();
            if (message === "User Registered Successfully") {
                alert('Registration successful! Please login.');
                window.location.href = 'login.html';
            } else {
                alert(message);
            }
        } else {
            alert('Server error occurred');
        }
    } catch (error) {
        console.error('Signup error:', error);
        alert('Error during registration');
    }
});
