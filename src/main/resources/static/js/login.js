document.addEventListener('DOMContentLoaded', () => {
    // If already logged in, redirect
    if (ApiService.isAuthenticated()) {
        ApiService.redirectBasedOnRole();
    }

    const loginForm = document.getElementById('loginForm');
    const emailInput = document.getElementById('email');
    const passwordInput = document.getElementById('password');
    const errorBox = document.getElementById('errorBox');
    const errorMessage = document.getElementById('errorMessage');
    const loginBtn = document.getElementById('loginBtn');
    const btnText = document.getElementById('btnText');
    const btnLoader = document.getElementById('btnLoader');

    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const email = emailInput.value.trim();
        const password = passwordInput.value;

        if (!email || !password) return;

        // UI Loading state
        btnText.style.display = 'none';
        btnLoader.style.display = 'block';
        loginBtn.disabled = true;
        errorBox.style.display = 'none';

        try {
            const response = await fetch('/api/auth/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ email, password })
            });

            if (!response.ok) {
                let errorTxt = 'Invalid credentials';
                if (response.status === 401) errorTxt = 'Incorrect email or password.';
                if (response.status === 404) errorTxt = 'User not found.';
                throw new Error(errorTxt);
            }

            const data = await response.json();
            
            // Success: save auth data
            localStorage.setItem('northhaul_token', data.accessToken);
            localStorage.setItem('northhaul_user', JSON.stringify({
                id: data.id,
                name: data.name,
                email: data.email,
                role: data.role
            }));

            // Redirect
            ApiService.redirectBasedOnRole();

        } catch (error) {
            errorMessage.textContent = error.message || 'Something went wrong. Please try again.';
            errorBox.style.display = 'block';
            
            // Reset UI
            btnText.style.display = 'block';
            btnLoader.style.display = 'none';
            loginBtn.disabled = false;
        }
    });
});
