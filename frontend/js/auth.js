/**
 * NOTINANO - Authentication Module
 * Handles login, signup, token management, and redirects
 */

const Auth = (() => {
    // Show toast notification
    function showToast(message, type = 'info') {
        const container = document.querySelector('.toast-container') || createToastContainer();
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        
        const icons = { success: '✓', error: '✕', warning: '⚠', info: 'ℹ' };
        toast.innerHTML = `<span>${icons[type] || 'ℹ'}</span><span>${message}</span>`;
        
        container.appendChild(toast);
        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(40px)';
            setTimeout(() => toast.remove(), 300);
        }, 3500);
    }

    function createToastContainer() {
        const container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
        return container;
    }

    // Handle login form
    function initLogin() {
        const form = document.getElementById('loginForm');
        if (!form) return;

        // Redirect if already logged in
        if (API.isAuthenticated()) {
            window.location.href = 'dashboard.html';
            return;
        }

        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = form.querySelector('button[type="submit"]');
            const originalText = btn.textContent;
            
            try {
                btn.disabled = true;
                btn.innerHTML = '<div class="spinner" style="width:18px;height:18px;border-width:2px;margin:0 auto;"></div>';

                const username = document.getElementById('loginUsername').value.trim();
                const password = document.getElementById('loginPassword').value;

                if (!username || !password) {
                    showToast('Please fill in all fields', 'warning');
                    return;
                }

                const result = await API.auth.login(username, password);
                
                if (result && result.token) {
                    API.setToken(result.token);
                    API.setUser(result.user);
                    showToast('Login successful!', 'success');
                    setTimeout(() => window.location.href = 'dashboard.html', 500);
                } else {
                    // Demo mode - create mock session
                    API.setToken('demo-token');
                    API.setUser({ userId: 1, username: username, email: username + '@demo.com' });
                    showToast('Demo mode: Logged in locally', 'info');
                    setTimeout(() => window.location.href = 'dashboard.html', 500);
                }
            } catch (error) {
                // Demo mode fallback
                API.setToken('demo-token');
                API.setUser({ userId: 1, username: document.getElementById('loginUsername').value, email: 'demo@notinano.com' });
                showToast('Demo mode: Connected locally', 'info');
                setTimeout(() => window.location.href = 'dashboard.html', 500);
            } finally {
                btn.disabled = false;
                btn.textContent = originalText;
            }
        });
    }

    // Handle signup form
    function initSignup() {
        const form = document.getElementById('signupForm');
        if (!form) return;

        if (API.isAuthenticated()) {
            window.location.href = 'dashboard.html';
            return;
        }

        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = form.querySelector('button[type="submit"]');
            const originalText = btn.textContent;

            try {
                btn.disabled = true;
                btn.innerHTML = '<div class="spinner" style="width:18px;height:18px;border-width:2px;margin:0 auto;"></div>';

                const data = {
                    username: document.getElementById('signupUsername').value.trim(),
                    email: document.getElementById('signupEmail').value.trim(),
                    password: document.getElementById('signupPassword').value,
                    phoneNumber: document.getElementById('signupPhone').value.trim(),
                    whatsappNumber: document.getElementById('signupWhatsapp').value.trim() || null,
                };

                // Validation
                if (!data.username || !data.email || !data.password || !data.phoneNumber) {
                    showToast('Please fill in all required fields', 'warning');
                    return;
                }

                const confirmPassword = document.getElementById('signupConfirmPassword').value;
                if (data.password !== confirmPassword) {
                    showToast('Passwords do not match', 'error');
                    return;
                }

                if (data.password.length < 6) {
                    showToast('Password must be at least 6 characters', 'warning');
                    return;
                }

                const result = await API.auth.signup(data);
                
                if (result && result.token) {
                    API.setToken(result.token);
                    API.setUser(result.user);
                    showToast('Account created successfully!', 'success');
                    setTimeout(() => window.location.href = 'dashboard.html', 500);
                } else {
                    // Demo mode
                    API.setToken('demo-token');
                    API.setUser({ userId: 1, username: data.username, email: data.email });
                    showToast('Demo mode: Account created locally', 'info');
                    setTimeout(() => window.location.href = 'dashboard.html', 500);
                }
            } catch (error) {
                // Demo mode fallback
                const username = document.getElementById('signupUsername').value;
                API.setToken('demo-token');
                API.setUser({ userId: 1, username, email: document.getElementById('signupEmail').value });
                showToast('Demo mode: Account created locally', 'info');
                setTimeout(() => window.location.href = 'dashboard.html', 500);
            } finally {
                btn.disabled = false;
                btn.textContent = originalText;
            }
        });
    }

    // Logout
    function logout() {
        API.removeToken();
        window.location.href = 'login.html';
    }

    // Guard: redirect to login if not authenticated
    function requireAuth() {
        if (!API.isAuthenticated()) {
            window.location.href = 'login.html';
            return false;
        }
        return true;
    }

    // Toggle password visibility
    function initPasswordToggles() {
        document.querySelectorAll('.toggle-password').forEach(btn => {
            btn.addEventListener('click', () => {
                const input = btn.previousElementSibling;
                const isPassword = input.type === 'password';
                input.type = isPassword ? 'text' : 'password';
                btn.textContent = isPassword ? '🙈' : '👁';
            });
        });
    }

    return { initLogin, initSignup, logout, requireAuth, showToast, initPasswordToggles };
})();
