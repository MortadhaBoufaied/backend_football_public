// Main admin JavaScript functionality
document.addEventListener('DOMContentLoaded', function() {
    initializeAdminPanel();
});

function initializeAdminPanel() {
    // Initialize tooltips
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    const tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });

    // Initialize popovers
    const popoverTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="popover"]'));
    const popoverList = popoverTriggerList.map(function (popoverTriggerEl) {
        return new bootstrap.Popover(popoverTriggerEl);
    });

    // Handle sidebar collapse
    handleSidebarCollapse();

    // Handle form submissions
    handleFormSubmissions();

    // Handle delete actions
    handleDeleteActions();

    // Handle search functionality
    handleSearch();

    // Initialize data tables
    initializeDataTables();

    // Handle refresh button
    handleRefreshButton();

    // Add global error handler
    window.addEventListener('error', handleGlobalError);
}

function handleSidebarCollapse() {
    const sidebarToggles = document.querySelectorAll('[data-bs-toggle="collapse"]');

    sidebarToggles.forEach(toggle => {
        toggle.addEventListener('click', function(e) {
            e.preventDefault();
            const targetSelector = this.getAttribute('href') || this.getAttribute('data-bs-target');
            if (!targetSelector) return;

            const target = document.querySelector(targetSelector);
            const icon = this.querySelector('.fa-chevron-down, .fa-chevron-right');

            if (target && icon) {
                // Toggle the collapse
                const bsCollapse = new bootstrap.Collapse(target, { toggle: true });

                // Update icon after collapse animation
                target.addEventListener('shown.bs.collapse', function() {
                    icon.classList.remove('fa-chevron-right');
                    icon.classList.add('fa-chevron-down');
                });

                target.addEventListener('hidden.bs.collapse', function() {
                    icon.classList.remove('fa-chevron-down');
                    icon.classList.add('fa-chevron-right');
                });
            }
        });
    });

    // Update all sidebar links to use /admin/view/ prefix
    const sidebarLinks = document.querySelectorAll('.sidebar .nav-link');
    sidebarLinks.forEach(link => {
        const href = link.getAttribute('href');
        if (href && !href.startsWith('/admin/view/') && href !== '#' && !href.startsWith('http')) {
            // Convert /admin/xxx to /admin/view/xxx
            if (href.startsWith('/admin/')) {
                const newHref = '/football-academy/api/admin/view' + href.substring(6);
                link.setAttribute('href', newHref);
            }
            // Convert root paths to /admin/view
            else if (href === '/' || href === '/admin') {
                link.setAttribute('href', '/football-academy/api/admin/view');
            }
        }
    });

    // Auto-expand active section
    const activeLink = document.querySelector('.sidebar .nav-link.active');
    if (activeLink) {
        const parentCollapse = activeLink.closest('.collapse');
        if (parentCollapse) {
            const bsCollapse = new bootstrap.Collapse(parentCollapse, { toggle: false });
            bsCollapse.show();

            // Update icon
            const toggle = document.querySelector(`[href="#${parentCollapse.id}"]`);
            if (toggle) {
                const icon = toggle.querySelector('.fa-chevron-down, .fa-chevron-right');
                if (icon) {
                    icon.classList.remove('fa-chevron-right');
                    icon.classList.add('fa-chevron-down');
                }
            }
        }
    }
}

function handleFormSubmissions() {
    const forms = document.querySelectorAll('form[data-ajax="true"]');

    forms.forEach(form => {
        form.addEventListener('submit', async function(e) {
            e.preventDefault();

            const submitButton = this.querySelector('button[type="submit"]');
            const originalText = AdminUtils.showLoading(submitButton);

            try {
                const formData = FormHandler.serializeForm(this);
                const url = this.action;
                const method = (this.getAttribute('data-method') || this.method || 'POST').toUpperCase();

                const result = await AdminUtils.apiCall(url, {
                    method: method,
                    body: JSON.stringify(formData)
                });

                AdminUtils.showSuccess('Operation completed successfully!');

                // Redirect if specified
                const redirect = this.getAttribute('data-redirect');
                if (redirect) {
                    setTimeout(() => {
                        window.location.href = redirect;
                    }, 1500);
                }

                // Call callback if specified
                const callback = this.getAttribute('data-callback');
                if (callback && typeof window[callback] === 'function') {
                    window[callback](result);
                }

            } catch (error) {
                AdminUtils.showError(error.message || 'An error occurred while processing your request.');
            } finally {
                AdminUtils.hideLoading(submitButton, originalText);
            }
        });
    });
}

function handleDeleteActions() {
    const deleteButtons = document.querySelectorAll('[data-action="delete"]');

    deleteButtons.forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            const url = this.getAttribute('data-url');
            const itemName = this.getAttribute('data-item-name') || 'this item';
            const redirect = this.getAttribute('data-redirect');

            AdminUtils.confirmAction(
                `Are you sure you want to delete ${itemName}? This action cannot be undone.`,
                async function() {
                    try {
                        await AdminUtils.apiCall(url, { method: 'DELETE' });
                        AdminUtils.showSuccess('Item deleted successfully!');

                        if (redirect) {
                            setTimeout(() => window.location.href = redirect, 1500);
                        } else {
                            const row = this.closest('tr');
                            if (row) {
                                row.style.opacity = '0';
                                setTimeout(() => {
                                    row.remove();
                                    const tbody = row.closest('tbody');
                                    if (tbody && tbody.children.length === 0) {
                                        tbody.innerHTML = `
                                            <tr>
                                                <td colspan="100%" class="text-center py-4 text-muted">
                                                    <i class="fas fa-inbox fa-2x mb-2"></i>
                                                    <p>No items found</p>
                                                </td>
                                            </tr>
                                        `;
                                    }
                                }, 300);
                            } else {
                                window.location.reload();
                            }
                        }
                    } catch (error) {
                        AdminUtils.showError(error.message || 'Failed to delete item');
                    }
                }.bind(this)
            );
        });
    });
}

function handleSearch() {
    const searchInputs = document.querySelectorAll('.search-box input');

    searchInputs.forEach(input => {
        const debouncedSearch = AdminUtils.debounce((value) => {
            const tableId = input.getAttribute('data-table');
            if (tableId) {
                const table = document.getElementById(tableId);
                if (table) {
                    filterTable(table, value);
                }
            }
        }, 300);

        input.addEventListener('input', (e) => {
            debouncedSearch(e.target.value);
        });
    });
}

function filterTable(table, searchText) {
    const tbody = table.querySelector('tbody');
    const rows = tbody.querySelectorAll('tr');
    const searchLower = searchText.toLowerCase();

    rows.forEach(row => {
        const text = row.textContent.toLowerCase();
        row.style.display = text.includes(searchLower) ? '' : 'none';
    });
}

function initializeDataTables() {
    const tables = document.querySelectorAll('table[data-sortable="true"]');

    tables.forEach(table => {
        const headers = table.querySelectorAll('th[data-sortable]');

        headers.forEach((header, index) => {
            header.style.cursor = 'pointer';
            header.title = 'Click to sort';

            header.addEventListener('click', () => {
                // Remove sort indicators from all headers
                headers.forEach(h => {
                    h.classList.remove('sorted-asc', 'sorted-desc');
                    const icon = h.querySelector('.sort-icon');
                    if (icon) icon.remove();
                });

                // Determine new sort direction
                const wasSorted = header.classList.contains('sorted-asc') || header.classList.contains('sorted-desc');
                const isAscending = !wasSorted || header.classList.contains('sorted-desc');

                // Add sort indicator
                header.classList.add(isAscending ? 'sorted-asc' : 'sorted-desc');

                const icon = document.createElement('i');
                icon.className = `sort-icon fas fa-${isAscending ? 'sort-up' : 'sort-down'} ms-1`;
                header.appendChild(icon);

                // Sort the table
                sortTable(table, index, isAscending);
            });
        });
    });
}

function sortTable(table, columnIndex, ascending) {
    const tbody = table.querySelector('tbody');
    const rows = Array.from(tbody.querySelectorAll('tr'));

    rows.sort((a, b) => {
        const aVal = a.cells[columnIndex].textContent.trim();
        const bVal = b.cells[columnIndex].textContent.trim();

        // Try to parse as number
        const aNum = parseFloat(aVal.replace(/[^\d.-]/g, ''));
        const bNum = parseFloat(bVal.replace(/[^\d.-]/g, ''));

        if (!isNaN(aNum) && !isNaN(bNum)) {
            return ascending ? aNum - bNum : bNum - aNum;
        }

        // Compare as strings
        return ascending ? aVal.localeCompare(bVal) : bVal.localeCompare(aVal);
    });

    // Clear and re-append sorted rows
    while (tbody.firstChild) {
        tbody.removeChild(tbody.firstChild);
    }
    rows.forEach(row => tbody.appendChild(row));
}

function handleRefreshButton() {
    const refreshBtn = document.getElementById('refreshBtn');
    if (refreshBtn) {
        refreshBtn.addEventListener('click', () => {
            const originalText = refreshBtn.innerHTML;
            refreshBtn.innerHTML = '<i class="fas fa-sync-alt fa-spin"></i> Refreshing...';
            refreshBtn.disabled = true;

            setTimeout(() => {
                window.location.reload();
            }, 1000);
        });
    }
}

function handleGlobalError(event) {
    console.error('Global error:', event.error);
    AdminUtils.showError('An unexpected error occurred. Please try again.');
}

// Update quick action URLs
function handleQuickAction(action) {
    switch (action) {
        case 'add-player':
            window.location.href = '/football-academy/api/admin/view/players/new';
            break;
        case 'schedule-activity':
            window.location.href = '/football-academy/api/admin/view/activities/new';
            break;
        case 'process-payment':
            window.location.href = '/football-academy/api/admin/view/payments';
            break;
        case 'send-notification':
            window.location.href = '/football-academy/api/admin/view/notifications';
            break;
        default:
            console.log('Unknown action:', action);
    }
}

// Export functions for use in other scripts
window.AdminUtils = AdminUtils;
window.FormHandler = FormHandler;
window.DataTableManager = DataTableManager;
window.StorageManager = StorageManager;
window.handleQuickAction = handleQuickAction;






