// Utility functions for the admin panel
class AdminUtils {
    static showLoading(button) {
        if (button) {
            const originalText = button.innerHTML;
            button.innerHTML = '<span class="loading-spinner me-2"></span>Loading...';
            button.disabled = true;
            return originalText;
        }
        return null;
    }

    static hideLoading(button, originalText) {
        if (button && originalText) {
            button.innerHTML = originalText;
            button.disabled = false;
        }
    }

    static showSuccess(message) {
        const successMessage = document.getElementById('successMessage');
        if (successMessage) {
            successMessage.textContent = message;
            new bootstrap.Modal(document.getElementById('successModal')).show();
        } else {
            this.showToast('Success', message, 'success');
        }
    }

    static showError(message) {
        const errorMessage = document.getElementById('errorMessage');
        if (errorMessage) {
            errorMessage.textContent = message;
            new bootstrap.Modal(document.getElementById('errorModal')).show();
        } else {
            this.showToast('Error', message, 'danger');
        }
    }

    static showToast(title, message, type = 'info') {
        // Create toast element
        const toastContainer = document.getElementById('toastContainer') || this.createToastContainer();
        const toastId = 'toast-' + Date.now();

        const toastHtml = `
            <div id="${toastId}" class="toast align-items-center text-bg-${type} border-0" role="alert">
                <div class="d-flex">
                    <div class="toast-body">
                        <strong>${title}:</strong> ${message}
                    </div>
                    <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
                </div>
            </div>
        `;

        toastContainer.insertAdjacentHTML('beforeend', toastHtml);
        const toastElement = document.getElementById(toastId);
        const toast = new bootstrap.Toast(toastElement);
        toast.show();

        // Remove toast from DOM after it's hidden
        toastElement.addEventListener('hidden.bs.toast', () => {
            toastElement.remove();
        });
    }

    static createToastContainer() {
        const container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container position-fixed top-0 end-0 p-3';
        container.style.zIndex = '9999';
        document.body.appendChild(container);
        return container;
    }

    static confirmAction(message, callback) {
        const confirmationMessage = document.getElementById('confirmationMessage');
        if (confirmationMessage) {
            confirmationMessage.textContent = message;
            const modal = new bootstrap.Modal(document.getElementById('confirmationModal'));

            const confirmBtn = document.getElementById('confirmAction');
            const handleConfirm = () => {
                callback();
                confirmBtn.removeEventListener('click', handleConfirm);
                modal.hide();
            };

            confirmBtn.addEventListener('click', handleConfirm);
            modal.show();
        } else {
            if (confirm(message)) {
                callback();
            }
        }
    }

    static formatDate(dateString) {
        if (!dateString) return '-';
        try {
            const date = new Date(dateString);
            return date.toLocaleDateString('en-US', {
                year: 'numeric',
                month: 'short',
                day: 'numeric'
            });
        } catch (e) {
            return dateString;
        }
    }

    static formatDateTime(dateString) {
        if (!dateString) return '-';
        try {
            const date = new Date(dateString);
            return date.toLocaleDateString('en-US', {
                year: 'numeric',
                month: 'short',
                day: 'numeric',
                hour: '2-digit',
                minute: '2-digit'
            });
        } catch (e) {
            return dateString;
        }
    }

    static formatCurrency(amount) {
        if (amount === null || amount === undefined) return '$0.00';
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(amount);
    }

    static getAuthToken() {
        // This should be implemented based on your auth storage
        // For now, we'll try to get it from localStorage or sessionStorage
        return localStorage.getItem('authToken') || sessionStorage.getItem('authToken');
    }

    static async apiCall(url, options = {}) {
        const token = this.getAuthToken();
        const headers = {
            'Content-Type': 'application/json',
            ...options.headers
        };

        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        try {
            const response = await fetch(url, {
                ...options,
                headers
            });

            if (response.status === 401) {
                // Token expired or invalid
                this.handleUnauthorized();
                throw new Error('Authentication required');
            }

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(`HTTP error! status: ${response.status} - ${errorText}`);
            }

            // Check if response has content
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                return await response.json();
            } else {
                return await response.text();
            }
        } catch (error) {
            console.error('API call failed:', error);
            throw error;
        }
    }

    static handleUnauthorized() {
        // Redirect to login or show login modal
        localStorage.removeItem('authToken');
        sessionStorage.removeItem('authToken');
        window.location.href = '/login';
    }

    static debounce(func, wait) {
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
}

// Form handling utilities
class FormHandler {
    static serializeForm(form) {
        const formData = new FormData(form);
        const flat = {};
        for (let [key, value] of formData.entries()) {
            if (flat[key]) {
                if (!Array.isArray(flat[key])) flat[key] = [flat[key]];
                flat[key].push(value);
            } else {
                flat[key] = value;
            }
        }
        return FormHandler.nestify(flat);
    }

    static nestify(flat) {
        const out = {};
        const setDeep = (obj, path, val) => {
            const parts = path.split('.');
            let cur = obj;
            for (let i = 0; i < parts.length; i++) {
                const k = parts[i];
                if (i === parts.length - 1) {
                    cur[k] = val;
                } else {
                    if (cur[k] == null || typeof cur[k] !== 'object') cur[k] = {};
                    cur = cur[k];
                }
            }
        };
        Object.keys(flat).forEach(k => setDeep(out, k, flat[k]));
        return out;
    }

    static flatten(obj, prefix = '', out = {}) {
        if (obj == null) return out;
        Object.keys(obj).forEach(k => {
            const v = obj[k];
            const key = prefix ? `${prefix}.${k}` : k;
            if (v != null && typeof v === 'object' && !Array.isArray(v)) {
                FormHandler.flatten(v, key, out);
            } else {
                out[key] = v;
            }
        });
        return out;
    }

    static validateRequired(form, fields) {
        let isValid = true;
        for (const field of fields) {
            const input = form.querySelector(`[name="${field}"]`);
            if (!input || !input.value.trim()) {
                input.classList.add('is-invalid');
                isValid = false;
            } else {
                input.classList.remove('is-invalid');
            }
        }
        return isValid;
    }

    static clearForm(form) {
        form.reset();
        form.querySelectorAll('.is-invalid').forEach(el => {
            el.classList.remove('is-invalid');
        });
        form.querySelectorAll('.is-valid').forEach(el => {
            el.classList.remove('is-valid');
        });
    }

    static setFormData(form, data) {
        Object.keys(data).forEach(key => {
            const element = form.querySelector(`[name="${key}"]`);
            if (element) {
                if (element.type === 'checkbox') {
                    element.checked = data[key];
                } else if (element.type === 'radio') {
                    const radio = form.querySelector(`[name="${key}"][value="${data[key]}"]`);
                    if (radio) radio.checked = true;
                } else {
                    element.value = data[key] || '';
                }
            }
        });
    }
}

// DataTable management
class DataTableManager {
    static init(tableId, options = {}) {
        const table = document.getElementById(tableId);
        if (!table) return null;

        const defaultOptions = {
            searchable: true,
            sortable: true,
            pageSize: 10,
            ...options
        };

        return {
            table,
            options: defaultOptions,
            currentPage: 1,
            sortColumn: null,
            sortDirection: 'asc',
            data: [],

            loadData: async (url) => {
                try {
                    this.showLoading();
                    const data = await AdminUtils.apiCall(url);
                    this.data = Array.isArray(data) ? data : [];
                    this.render();
                    this.hideLoading();
                    return this.data;
                } catch (error) {
                    this.hideLoading();
                    AdminUtils.showError('Failed to load data: ' + error.message);
                    return [];
                }
            },

            showLoading: () => {
                const tbody = table.querySelector('tbody');
                tbody.innerHTML = `
                    <tr>
                        <td colspan="${table.querySelectorAll('thead th').length}" class="text-center py-4">
                            <div class="loading-spinner"></div>
                            <p class="mt-2 mb-0">Loading data...</p>
                        </td>
                    </tr>
                `;
            },

            hideLoading: () => {
                // Loading state will be replaced by render()
            },

            render: () => {
                const tbody = table.querySelector('tbody');
                if (this.data.length === 0) {
                    tbody.innerHTML = `
                        <tr>
                            <td colspan="${table.querySelectorAll('thead th').length}" class="text-center py-4">
                                <i class="fas fa-inbox fa-3x text-muted mb-3"></i>
                                <p class="text-muted">No data available</p>
                            </td>
                        </tr>
                    `;
                    return;
                }

                let rows = [...this.data];

                // Apply sorting
                if (this.sortColumn !== null) {
                    rows.sort((a, b) => {
                        const aVal = this.getValue(a, this.sortColumn);
                        const bVal = this.getValue(b, this.sortColumn);

                        if (this.sortDirection === 'asc') {
                            return aVal < bVal ? -1 : aVal > bVal ? 1 : 0;
                        } else {
                            return aVal > bVal ? -1 : aVal < bVal ? 1 : 0;
                        }
                    });
                }

                // Apply pagination
                const startIndex = (this.currentPage - 1) * this.options.pageSize;
                const endIndex = startIndex + this.options.pageSize;
                const pageRows = rows.slice(startIndex, endIndex);

                tbody.innerHTML = pageRows.map(row => this.renderRow(row)).join('');

                this.updatePagination(rows.length);
            },

            getValue: (obj, path) => {
                return path.split('.').reduce((o, p) => o ? o[p] : '', obj);
            },

            renderRow: (row) => {
                // This should be implemented by the specific table
                return '<tr><td>Override this method</td></tr>';
            },

            updatePagination: (totalRows) => {
                const totalPages = Math.ceil(totalRows / this.options.pageSize);
                const pagination = table.parentNode.querySelector('.pagination');
                if (pagination) {
                    // Update pagination controls
                    // Implementation depends on your specific needs
                }
            },

            sort: (columnIndex, ascending = true) => {
                this.sortColumn = columnIndex;
                this.sortDirection = ascending ? 'asc' : 'desc';
                this.render();
            },

            search: (query) => {
                // Implement search functionality
                this.currentPage = 1;
                this.render();
            }
        };
    }
}

// Local storage utilities
class StorageManager {
    static set(key, value) {
        try {
            localStorage.setItem(key, JSON.stringify(value));
            return true;
        } catch (e) {
            console.error('Failed to save to localStorage:', e);
            return false;
        }
    }

    static get(key, defaultValue = null) {
        try {
            const item = localStorage.getItem(key);
            return item ? JSON.parse(item) : defaultValue;
        } catch (e) {
            console.error('Failed to read from localStorage:', e);
            return defaultValue;
        }
    }

    static remove(key) {
        try {
            localStorage.removeItem(key);
            return true;
        } catch (e) {
            console.error('Failed to remove from localStorage:', e);
            return false;
        }
    }

    static clear() {
        try {
            localStorage.clear();
            return true;
        } catch (e) {
            console.error('Failed to clear localStorage:', e);
            return false;
        }
    }
}






