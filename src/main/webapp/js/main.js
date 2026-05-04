// Utility functions for API calls
const API_BASE = '/BookHive/api';

async function fetchAPI(endpoint, options = {}) {
    try {
        const response = await fetch(`${API_BASE}${endpoint}`, options);
        if (!response.ok) {
            if (response.status === 401) {
                // Unauthorized, redirect to login or clear state
                localStorage.removeItem('user');
                updateNav();
                throw new Error('Unauthorized');
            }
        }
        return await response.json();
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// Check if user is logged in
async function checkAuth() {
    try {
        const res = await fetchAPI('/auth/me');
        if (res.status === 'success') {
            localStorage.setItem('user', JSON.stringify(res.user));
        } else {
            localStorage.removeItem('user');
        }
    } catch (e) {
        localStorage.removeItem('user');
    }
    updateNav();
}

// Update Navigation based on auth state
function updateNav() {
    const user = JSON.parse(localStorage.getItem('user'));
    const navLinks = document.getElementById('nav-links');
    if (!navLinks) return;

    if (user) {
        navLinks.innerHTML = `
            <span>Welcome, ${user.username}</span>
            <a href="index.html">Browse</a>
            <a href="add-book.html" class="btn btn-primary">Sell a Book</a>
            <a href="#" onclick="logout()" class="btn">Logout</a>
        `;
    } else {
        navLinks.innerHTML = `
            <a href="index.html">Browse</a>
            <a href="login.html" class="btn">Login</a>
            <a href="register.html" class="btn btn-primary">Register</a>
        `;
    }
}

// Logout function
async function logout() {
    try {
        await fetchAPI('/auth/logout', { method: 'POST' });
        localStorage.removeItem('user');
        window.location.href = 'index.html';
    } catch (e) {
        console.error('Logout failed');
    }
}

// Initialize common elements
document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
});
