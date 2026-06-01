/**
 * NOTINANO - API Client
 * Centralized HTTP client with JWT token management
 */

const API = (() => {
    const BASE_URL = 'http://localhost:8080/api';

    // Token management
    function getToken() {
        return localStorage.getItem('notinano_token');
    }

    function setToken(token) {
        localStorage.setItem('notinano_token', token);
    }

    function removeToken() {
        localStorage.removeItem('notinano_token');
        localStorage.removeItem('notinano_user');
    }

    function getUser() {
        const u = localStorage.getItem('notinano_user');
        return u ? JSON.parse(u) : null;
    }

    function setUser(user) {
        localStorage.setItem('notinano_user', JSON.stringify(user));
    }

    function isAuthenticated() {
        return !!getToken();
    }

    // HTTP helpers
    async function request(endpoint, options = {}) {
        const url = `${BASE_URL}${endpoint}`;
        const headers = {
            'Content-Type': 'application/json',
            ...options.headers,
        };

        const token = getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        try {
            const response = await fetch(url, {
                ...options,
                headers,
            });

            // Handle 401 - redirect to login
            if (response.status === 401) {
                removeToken();
                if (!window.location.pathname.includes('login') && 
                    !window.location.pathname.includes('signup') &&
                    !window.location.pathname.includes('index')) {
                    window.location.href = 'login.html';
                }
                throw new Error('Unauthorized');
            }

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.error || `Request failed with status ${response.status}`);
            }

            return data;
        } catch (error) {
            if (error.name === 'TypeError' && error.message.includes('fetch')) {
                console.warn('API server unreachable, using demo mode');
                return null;
            }
            throw error;
        }
    }

    async function get(endpoint) {
        return request(endpoint, { method: 'GET' });
    }

    async function post(endpoint, body) {
        return request(endpoint, {
            method: 'POST',
            body: JSON.stringify(body),
        });
    }

    async function put(endpoint, body) {
        return request(endpoint, {
            method: 'PUT',
            body: JSON.stringify(body),
        });
    }

    async function del(endpoint) {
        return request(endpoint, { method: 'DELETE' });
    }

    // Auth endpoints
    const auth = {
        login: (username, password) => post('/auth/login', { username, password }),
        signup: (data) => post('/auth/signup', data),
        health: () => get('/auth/health'),
    };

    // Events endpoints
    const events = {
        getAll: () => get('/events'),
        getUpcoming: () => get('/events/upcoming'),
        getByType: (type) => get(`/events?type=${type}`),
        getByDate: (date) => get(`/events?date=${date}`),
        getById: (id) => get(`/events/${id}`),
        create: (data) => post('/events', data),
        update: (id, data) => put(`/events/${id}`, data),
        delete: (id) => del(`/events/${id}`),
    };

    // Routines endpoints
    const routines = {
        getAll: () => get('/routines'),
        getByDay: (day) => get(`/routines?day=${day}`),
        getById: (id) => get(`/routines/${id}`),
        create: (data) => post('/routines', data),
        update: (id, data) => put(`/routines/${id}`, data),
        delete: (id) => del(`/routines/${id}`),
    };

    // Notes endpoints
    const notes = {
        getAll: () => get('/notes'),
        getByDate: (date) => get(`/notes/date/${date}`),
        create: (data) => post('/notes', data),
        update: (id, data) => put(`/notes/${id}`, data),
        delete: (id) => del(`/notes/${id}`),
    };

    // Notifications endpoints
    const notifications = {
        getLogs: () => get('/notifications'),
        getPending: () => get('/notifications/pending'),
    };

    return {
        getToken, setToken, removeToken,
        getUser, setUser, isAuthenticated,
        auth, events, routines, notes, notifications,
    };
})();
