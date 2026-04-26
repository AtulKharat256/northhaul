// Base API configuration and utilities
const API_URL = '/api';

const ApiService = {
    
    // Check if user is logged in
    isAuthenticated() {
        return !!localStorage.getItem('northhaul_token');
    },

    // Get current token
    getToken() {
        return localStorage.getItem('northhaul_token');
    },

    // Get parsed user data
    getUser() {
        const userStr = localStorage.getItem('northhaul_user');
        return userStr ? JSON.parse(userStr) : null;
    },

    // Format headers with authorization
    getHeaders() {
        const headers = {
            'Content-Type': 'application/json'
        };
        const token = this.getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        return headers;
    },

    // Handle logout
    logout() {
        localStorage.removeItem('northhaul_token');
        localStorage.removeItem('northhaul_user');
        window.location.href = '/login.html';
    },

    // Redirect to dashboard based on role
    redirectBasedOnRole() {
        const user = this.getUser();
        if (!user) {
            window.location.href = '/login.html';
            return;
        }

        if (user.role === 'ROLE_DRIVER') {
            window.location.href = '/driver.html';
        } else {
            window.location.href = '/dashboard.html';
        }
    }
};
