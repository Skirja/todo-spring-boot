/**
 * Todo App - Main JavaScript File
 *
 * This file contains all the helper functions and API utilities
 * for the Todo application.
 */

// Dark Mode Functions
/**
 * Initialize dark mode based on localStorage or system preference
 */
function initDarkMode() {
    const darkMode = localStorage.getItem('darkMode');
    const systemPrefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;

    if (darkMode === 'true' || (!darkMode && systemPrefersDark)) {
        document.documentElement.classList.add('dark');
    } else {
        document.documentElement.classList.remove('dark');
    }
}

/**
 * Toggle dark mode on/off and save preference to localStorage
 */
function toggleDarkMode() {
    const html = document.documentElement;
    const isDark = html.classList.toggle('dark');
    localStorage.setItem('darkMode', isDark ? 'true' : 'false');
}

// API Configuration
const API_BASE = '/api';

/**
 * Get the JWT token from localStorage
 * @returns {string|null} The JWT token or null if not found
 */
function getToken() {
    return localStorage.getItem('token');
}

/**
 * Get the current username from localStorage
 * @returns {string|null} The username or null if not found
 */
function getUsername() {
    return localStorage.getItem('username');
}

/**
 * Make an authenticated API request
 * @param {string} endpoint - The API endpoint
 * @param {string} method - HTTP method (GET, POST, PUT, DELETE, PATCH)
 * @param {Object} data - Request body data (optional)
 * @returns {Promise<Response>} The fetch response
 */
async function apiRequest(endpoint, method = 'GET', data = null) {
    const token = getToken();
    const headers = {
        'Content-Type': 'application/json'
    };

    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    const config = {
        method,
        headers
    };

    if (data) {
        config.body = JSON.stringify(data);
    }

    const response = await fetch(`${API_BASE}${endpoint}`, config);

    // Handle 401 Unauthorized - token expired or invalid
    if (response.status === 401) {
        logout();
        throw new Error('Unauthorized');
    }

    return response;
}

/**
 * Authentication API Functions
 */

/**
 * Login with username/email and password
 * @param {string} usernameOrEmail - Username or email
 * @param {string} password - Password
 * @returns {Promise<Object>} Response data with token
 */
async function login(usernameOrEmail, password) {
    const response = await apiRequest('/auth/login', 'POST', {
        usernameOrEmail,
        password
    });

    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Login failed');
    }

    return response.json();
}

/**
 * Register a new user
 * @param {string} username - Username
 * @param {string} email - Email address
 * @param {string} password - Password
 * @returns {Promise<Object>} Response data
 */
async function register(username, email, password) {
    const response = await apiRequest('/auth/register', 'POST', {
        username,
        email,
        password
    });

    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Registration failed');
    }

    return response.json();
}

/**
 * Logout and clear stored credentials
 */
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    window.location.href = '/login';
}

/**
 * Todo API Functions
 */

/**
 * Get all todos with optional filters
 * @param {Object} filters - Filter parameters
 * @param {number} filters.categoryId - Filter by category ID
 * @param {string} filters.priority - Filter by priority (LOW, MEDIUM, HIGH)
 * @param {boolean} filters.completed - Filter by completion status
 * @param {string} filters.sortBy - Sort field (dueDate, priority, createdDate, title)
 * @returns {Promise<Array>} Array of todos
 */
async function getTodos(filters = {}) {
    const params = new URLSearchParams();

    if (filters.categoryId) params.append('categoryId', filters.categoryId);
    if (filters.priority) params.append('priority', filters.priority);
    if (filters.completed !== undefined) params.append('completed', filters.completed);
    if (filters.sortBy) params.append('sortBy', filters.sortBy);

    const endpoint = `/todos${params.toString() ? '?' + params.toString() : ''}`;
    const response = await apiRequest(endpoint);

    if (!response.ok) {
        throw new Error('Failed to fetch todos');
    }

    return response.json();
}

/**
 * Get a single todo by ID
 * @param {number} id - Todo ID
 * @returns {Promise<Object>} Todo object
 */
async function getTodoById(id) {
    const response = await apiRequest(`/todos/${id}`);

    if (!response.ok) {
        throw new Error('Failed to fetch todo');
    }

    return response.json();
}

/**
 * Create a new todo
 * @param {Object} todo - Todo data
 * @param {string} todo.title - Todo title
 * @param {string} todo.description - Todo description
 * @param {string} todo.priority - Priority level (LOW, MEDIUM, HIGH)
 * @param {number} todo.categoryId - Category ID
 * @param {string} todo.dueDate - Due date (YYYY-MM-DD format)
 * @returns {Promise<Object>} Created todo
 */
async function createTodo(todo) {
    const response = await apiRequest('/todos', 'POST', todo);

    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Failed to create todo');
    }

    return response.json();
}

/**
 * Update an existing todo
 * @param {number} id - Todo ID
 * @param {Object} todo - Updated todo data
 * @returns {Promise<Object>} Updated todo
 */
async function updateTodo(id, todo) {
    const response = await apiRequest(`/todos/${id}`, 'PUT', todo);

    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Failed to update todo');
    }

    return response.json();
}

/**
 * Delete a todo
 * @param {number} id - Todo ID
 * @returns {Promise<boolean>} Success status
 */
async function deleteTodoById(id) {
    const response = await apiRequest(`/todos/${id}`, 'DELETE');

    if (!response.ok) {
        throw new Error('Failed to delete todo');
    }

    return response.ok;
}

/**
 * Toggle todo completion status
 * @param {number} id - Todo ID
 * @returns {Promise<Object>} Updated todo
 */
async function toggleTodoStatus(id) {
    const response = await apiRequest(`/todos/${id}/toggle`, 'PATCH');

    if (!response.ok) {
        throw new Error('Failed to toggle todo status');
    }

    return response.json();
}

/**
 * Category API Functions
 */

/**
 * Get all categories
 * @returns {Promise<Array>} Array of categories
 */
async function getCategories() {
    const response = await apiRequest('/categories');

    if (!response.ok) {
        throw new Error('Failed to fetch categories');
    }

    return response.json();
}

/**
 * Create a new category
 * @param {Object} category - Category data
 * @param {string} category.name - Category name
 * @returns {Promise<Object>} Created category
 */
async function createCategory(category) {
    const response = await apiRequest('/categories', 'POST', category);

    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Failed to create category');
    }

    return response.json();
}

/**
 * Update a category
 * @param {number} id - Category ID
 * @param {Object} category - Updated category data
 * @returns {Promise<Object>} Updated category
 */
async function updateCategory(id, category) {
    const response = await apiRequest(`/categories/${id}`, 'PUT', category);

    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Failed to update category');
    }

    return response.json();
}

/**
 * Delete a category
 * @param {number} id - Category ID
 * @returns {Promise<boolean>} Success status
 */
async function deleteCategoryById(id) {
    const response = await apiRequest(`/categories/${id}`, 'DELETE');

    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Failed to delete category');
    }

    return response.ok;
}

/**
 * UI Helper Functions
 */

/**
 * Show an alert message (Tailwind styled)
 * @param {string} type - Alert type (success, error, warning, info)
 * @param {string} message - Alert message
 * @param {number} duration - Duration in milliseconds (default: 5000)
 */
function showAlert(type, message, duration = 5000) {
    const alertContainer = document.getElementById('alertContainer');
    if (!alertContainer) return;

    // Map 'danger' to 'error' for consistency
    const alertType = type === 'danger' ? 'error' : type;

    const styles = {
        success: 'bg-emerald-50 text-emerald-800 border-emerald-200',
        error: 'bg-rose-50 text-rose-800 border-rose-200',
        warning: 'bg-amber-50 text-amber-800 border-amber-200',
        info: 'bg-sky-50 text-sky-800 border-sky-200'
    };

    const icons = {
        success: '<path stroke-linecap="round" stroke-linejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />',
        error: '<path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />',
        warning: '<path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m9-.75a9 9 0 11-18 0 9 9 0 0118 0zm-9 3.75h.008v.008H12v-.008z" />',
        info: '<path stroke-linecap="round" stroke-linejoin="round" d="M11.25 11.25l.041-.02a.75.75 0 011.063.852l-.708 2.836a.75.75 0 001.063.853l.041-.021M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9-3.75h.008v.008H12V8.25z" />'
    };

    const styleClass = styles[alertType] || styles.info;
    const iconSvg = icons[alertType] || icons.info;

    const alertHTML = `
        <div class="alert-slide-in flex items-center justify-between p-4 mb-4 rounded-lg border ${styleClass}" role="alert">
            <div class="flex items-center">
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-5 h-5 mr-2 flex-shrink-0">
                    ${iconSvg}
                </svg>
                <span>${message}</span>
            </div>
            <button type="button" onclick="this.parentElement.remove()" class="ml-4 text-current opacity-70 hover:opacity-100" aria-label="Close">
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-4 h-4">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
                </svg>
            </button>
        </div>
    `;

    alertContainer.innerHTML = alertHTML;

    // Auto-dismiss after duration
    if (duration > 0) {
        setTimeout(() => {
            const alert = alertContainer.querySelector('.alert-slide-in');
            if (alert) {
                alert.style.opacity = '0';
                alert.style.transform = 'translateY(-10px)';
                alert.style.transition = 'all 0.3s ease';
                setTimeout(() => alert.remove(), 300);
            }
        }, duration);
    }
}

/**
 * Clear all alerts
 */
function clearAlerts() {
    const alertContainer = document.getElementById('alertContainer');
    if (alertContainer) {
        alertContainer.innerHTML = '';
    }
}

/**
 * Escape HTML to prevent XSS
 * @param {string} text - Text to escape
 * @returns {string} Escaped text
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * Format a date for display
 * @param {string} dateString - Date string in ISO format
 * @param {string} format - Format type ('short', 'long', 'time')
 * @returns {string} Formatted date
 */
function formatDate(dateString, format = 'short') {
    const date = new Date(dateString);

    const options = {
        short: { year: 'numeric', month: 'short', day: 'numeric' },
        long: { year: 'numeric', month: 'long', day: 'numeric', hour: '2-digit', minute: '2-digit' },
        time: { hour: '2-digit', minute: '2-digit' }
    };

    return date.toLocaleDateString('en-US', options[format] || options.short);
}

/**
 * Check if a date is overdue
 * @param {string} dateString - Date string to check
 * @returns {boolean} True if date is in the past
 */
function isOverdue(dateString) {
    const date = new Date(dateString);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    return date < today;
}

/**
 * Check if a date is today
 * @param {string} dateString - Date string to check
 * @returns {boolean} True if date is today
 */
function isToday(dateString) {
    const date = new Date(dateString);
    const today = new Date();
    return date.getDate() === today.getDate() &&
           date.getMonth() === today.getMonth() &&
           date.getFullYear() === today.getFullYear();
}

/**
 * Get CSS class for priority (Tailwind styled)
 * @param {string} priority - Priority level (LOW, MEDIUM, HIGH)
 * @returns {string} CSS class name
 */
function getPriorityClass(priority) {
    const classes = {
        'LOW': 'bg-emerald-100 text-emerald-700',
        'MEDIUM': 'bg-amber-100 text-amber-700',
        'HIGH': 'bg-rose-100 text-rose-700'
    };
    return classes[priority] || 'bg-slate-100 text-slate-700';
}

/**
 * Show a loading state on a button (Tailwind styled)
 * @param {HTMLElement} button - Button element
 * @param {string} loadingText - Text to show while loading
 * @returns {Function} Function to restore button state
 */
function setButtonLoading(button, loadingText = 'Loading...') {
    const originalText = button.innerHTML;
    const spinner = '<svg class="animate-spin h-5 w-5 mr-2 inline" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>';

    button.disabled = true;
    button.innerHTML = spinner + loadingText;

    return function restoreButton() {
        button.disabled = false;
        button.innerHTML = originalText;
    };
}

/**
 * Validate email format
 * @param {string} email - Email to validate
 * @returns {boolean} True if email is valid
 */
function isValidEmail(email) {
    const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return re.test(email);
}

/**
 * Validate password strength
 * @param {string} password - Password to validate
 * @returns {Object} Validation result with valid flag and message
 */
function validatePassword(password) {
    if (password.length < 6) {
        return { valid: false, message: 'Password must be at least 6 characters long' };
    }

    if (!/[a-z]/.test(password)) {
        return { valid: false, message: 'Password must contain at least one lowercase letter' };
    }

    if (!/[A-Z]/.test(password)) {
        return { valid: false, message: 'Password must contain at least one uppercase letter' };
    }

    if (!/[0-9]/.test(password)) {
        return { valid: false, message: 'Password must contain at least one number' };
    }

    return { valid: true, message: 'Password is strong' };
}

/**
 * Debounce function to limit execution rate
 * @param {Function} func - Function to debounce
 * @param {number} wait - Wait time in milliseconds
 * @returns {Function} Debounced function
 */
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

/**
 * Sort array of objects by a key
 * @param {Array} array - Array to sort
 * @param {string} key - Key to sort by
 * @param {string} order - Sort order ('asc' or 'desc')
 * @returns {Array} Sorted array
 */
function sortByKey(array, key, order = 'asc') {
    return array.sort((a, b) => {
        const aVal = a[key];
        const bVal = b[key];

        if (aVal < bVal) return order === 'asc' ? -1 : 1;
        if (aVal > bVal) return order === 'asc' ? 1 : -1;
        return 0;
    });
}

/**
 * Filter array of objects by a key
 * @param {Array} array - Array to filter
 * @param {string} key - Key to filter by
 * @param {*} value - Value to match
 * @returns {Array} Filtered array
 */
function filterByKey(array, key, value) {
    return array.filter(item => item[key] === value);
}

/**
 * Group array of objects by a key
 * @param {Array} array - Array to group
 * @param {string} key - Key to group by
 * @returns {Object} Grouped object
 */
function groupByKey(array, key) {
    return array.reduce((groups, item) => {
        const group = item[key] || 'uncategorized';
        if (!groups[group]) {
            groups[group] = [];
        }
        groups[group].push(item);
        return groups;
    }, {});
}

/**
 * Initialize the application
 */
function initApp() {
    // Check if user is authenticated
    const token = getToken();
    const currentPath = window.location.pathname;

    if (!token && currentPath !== '/login' && currentPath !== '/register') {
        window.location.href = '/login';
        return;
    }

    // Set username in UI if available
    const username = getUsername();
    const usernameElement = document.getElementById('usernameDisplay');
    if (usernameElement && username) {
        usernameElement.textContent = username;
    }
}

// Initialize app when DOM is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initApp);
} else {
    initApp();
}

// Export functions for use in other scripts
window.TodoApp = {
    // API functions
    apiRequest,
    login,
    register,
    logout,
    getTodos,
    getTodoById,
    createTodo,
    updateTodo,
    deleteTodoById,
    toggleTodoStatus,
    getCategories,
    createCategory,
    updateCategory,
    deleteCategoryById,
    // Helper functions
    getToken,
    getUsername,
    showAlert,
    clearAlerts,
    escapeHtml,
    formatDate,
    isOverdue,
    isToday,
    getPriorityClass,
    setButtonLoading,
    isValidEmail,
    validatePassword,
    debounce,
    sortByKey,
    filterByKey,
    groupByKey,
    // Dark mode functions
    initDarkMode,
    toggleDarkMode
};
