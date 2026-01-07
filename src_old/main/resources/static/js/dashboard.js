// Dashboard specific functionality
document.addEventListener('DOMContentLoaded', function() {
    initializeDashboard();
});

async function initializeDashboard() {
    await loadDashboardData();
    initializeCharts();
    setupEventListeners();
}

async function loadDashboardData() {
    try {
        showDashboardLoading();

        // Load data in parallel
        const [players, activities, payments, stats] = await Promise.all([
            loadRecentPlayers(),
            loadUpcomingActivities(),
            loadRecentPayments(),
            loadDashboardStats()
        ]);

        updateDashboardUI({ players, activities, payments, stats });

    } catch (error) {
        console.error('Failed to load dashboard data:', error);
        AdminUtils.showError('Failed to load dashboard data');
    } finally {
        hideDashboardLoading();
    }
}

async function loadRecentPlayers() {
    try {
        const response = await AdminUtils.apiCall('/players?limit=5');
        return Array.isArray(response) ? response : [];
    } catch (error) {
        console.error('Failed to load recent players:', error);
        return [];
    }
}

async function loadUpcomingActivities() {
    try {
        const response = await AdminUtils.apiCall('/activities/upcoming');
        return Array.isArray(response) ? response : [];
    } catch (error) {
        console.error('Failed to load upcoming activities:', error);
        return [];
    }
}

async function loadRecentPayments() {
    try {
        const response = await AdminUtils.apiCall('/payments?limit=5');
        return Array.isArray(response) ? response : [];
    } catch (error) {
        console.error('Failed to load recent payments:', error);
        return [];
    }
}

async function loadDashboardStats() {
    try {
        // Try to get stats from your API
        // If you don't have a dedicated stats endpoint, calculate from existing data
        const [players, trainers, parents, payments, activities] = await Promise.all([
            AdminUtils.apiCall('/players').catch(() => []),
            AdminUtils.apiCall('/trainers').catch(() => []),
            AdminUtils.apiCall('/parents').catch(() => []),
            AdminUtils.apiCall('/payments').catch(() => []),
            AdminUtils.apiCall('/activities').catch(() => [])
        ]);

        const monthlyRevenue = Array.isArray(payments) ?
            payments.filter(p => p.isPaid && isThisMonth(p.mois))
                .reduce((sum, p) => sum + (p.montant || 0), 0) : 0;

        const today = new Date();
        const upcomingActivities = Array.isArray(activities) ?
            activities.filter(a => new Date(a.date) >= today).length : 0;

        return {
            totalPlayers: Array.isArray(players) ? players.length : 0,
            totalTrainers: Array.isArray(trainers) ? trainers.length : 0,
            totalParents: Array.isArray(parents) ? parents.length : 0,
            monthlyRevenue: monthlyRevenue,
            upcomingActivities: upcomingActivities
        };

    } catch (error) {
        console.error('Failed to load dashboard stats:', error);
        return {
            totalPlayers: 0,
            totalTrainers: 0,
            totalParents: 0,
            monthlyRevenue: 0,
            upcomingActivities: 0
        };
    }
}

function isThisMonth(dateString) {
    const date = new Date(dateString);
    const now = new Date();
    return date.getMonth() === now.getMonth() && date.getFullYear() === now.getFullYear();
}

function showDashboardLoading() {
    const loadingElements = document.querySelectorAll('.dashboard-loading');
    loadingElements.forEach(el => {
        el.style.display = 'block';
    });

    const contentElements = document.querySelectorAll('.dashboard-content');
    contentElements.forEach(el => {
        el.style.display = 'none';
    });
}

function hideDashboardLoading() {
    const loadingElements = document.querySelectorAll('.dashboard-loading');
    loadingElements.forEach(el => {
        el.style.display = 'none';
    });

    const contentElements = document.querySelectorAll('.dashboard-content');
    contentElements.forEach(el => {
        el.style.display = 'block';
    });
}

function updateDashboardUI(data) {
    updateStatsCards(data.stats);
    updateRecentPlayersTable(data.players);
    updateUpcomingActivitiesTable(data.activities);
    updateRecentPaymentsTable(data.payments);
}

function updateStatsCards(stats) {
    if (!stats) return;

    const elements = {
        players: document.getElementById('stats-players'),
        trainers: document.getElementById('stats-trainers'),
        parents: document.getElementById('stats-parents'),
        revenue: document.getElementById('stats-revenue'),
        activities: document.getElementById('stats-activities')
    };

    if (elements.players) elements.players.textContent = stats.totalPlayers || 0;
    if (elements.trainers) elements.trainers.textContent = stats.totalTrainers || 0;
    if (elements.parents) elements.parents.textContent = stats.totalParents || 0;
    if (elements.revenue) elements.revenue.textContent = AdminUtils.formatCurrency(stats.monthlyRevenue || 0);
    if (elements.activities) elements.activities.textContent = stats.upcomingActivities || 0;
}

function updateRecentPlayersTable(players) {
    const tbody = document.querySelector('#recentPlayersTable tbody');
    if (!tbody || !players) return;

    if (players.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="4" class="text-center py-4 text-muted">
                    <i class="fas fa-users fa-2x mb-2"></i>
                    <p>No players found</p>
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = players.map(player => `
        <tr>
            <td>
                <div class="d-flex align-items-center">
                    <div class="flex-shrink-0">
                        <img src="${player.imageUrl || '/images/default-avatar.png'}" 
                             alt="${player.user?.nom || 'Player'}" 
                             class="rounded-circle" width="40" height="40"
                             onerror="this.src='/images/default-avatar.png'">
                    </div>
                    <div class="flex-grow-1 ms-3">
                        <strong>${player.user?.nom || 'N/A'}</strong>
                        ${player.position ? `<br><small class="text-muted">${player.position}</small>` : ''}
                    </div>
                </div>
            </td>
            <td>${player.age || '-'}</td>
            <td>${player.division?.nom || '-'}</td>
            <td>
                <span class="badge ${player.isPaid ? 'badge-paid' : 'badge-pending'}">
                    ${player.isPaid ? 'Paid' : 'Pending'}
                </span>
            </td>
        </tr>
    `).join('');
}

function updateUpcomingActivitiesTable(activities) {
    const tbody = document.querySelector('#upcomingActivitiesTable tbody');
    if (!tbody || !activities) return;

    if (activities.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="4" class="text-center py-4 text-muted">
                    <i class="fas fa-calendar fa-2x mb-2"></i>
                    <p>No upcoming activities</p>
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = activities.map(activity => `
        <tr>
            <td>
                <strong>${activity.titre || 'Untitled Activity'}</strong>
                ${activity.description ? `<br><small class="text-muted">${activity.description}</small>` : ''}
            </td>
            <td>${AdminUtils.formatDate(activity.date)}</td>
            <td>
                <span class="badge ${activity.opponent ? 'bg-danger' : 'bg-success'}">
                    ${activity.opponent ? 'Match' : 'Training'}
                </span>
            </td>
            <td>${activity.lieu || '-'}</td>
        </tr>
    `).join('');
}

function updateRecentPaymentsTable(payments) {
    const tbody = document.querySelector('#recentPaymentsTable tbody');
    if (!tbody) return;

    if (!payments || payments.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="4" class="text-center py-4 text-muted">
                    <i class="fas fa-money-bill-wave fa-2x mb-2"></i>
                    <p>No recent payments</p>
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = payments.map(payment => `
        <tr>
            <td>
                <strong>${AdminUtils.formatCurrency(payment.montant || 0)}</strong>
                <br><small class="text-muted">For ${AdminUtils.formatDate(payment.mois)}</small>
            </td>
            <td>${payment.playerId ? `Player ${payment.playerId}` : 'N/A'}</td>
            <td>
                <span class="badge ${payment.isPaid ? 'badge-paid' : 'badge-pending'}">
                    ${payment.isPaid ? 'Paid' : 'Pending'}
                </span>
            </td>
            <td>${AdminUtils.formatDateTime(payment.createdAt)}</td>
        </tr>
    `).join('');
}

function initializeCharts() {
    // Initialize performance chart
    initPerformanceChart();

    // Initialize revenue chart
    initRevenueChart();
}

function initPerformanceChart() {
    const ctx = document.getElementById('performanceChart');
    if (!ctx) return;

    // Sample data - replace with actual data from your API
    const data = {
        labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
        datasets: [{
            label: 'Player Performance',
            data: [65, 59, 80, 81, 56, 72],
            borderColor: '#007bff',
            backgroundColor: 'rgba(0, 123, 255, 0.1)',
            tension: 0.4,
            fill: true
        }]
    };

    new Chart(ctx, {
        type: 'line',
        data: data,
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: false
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100
                }
            }
        }
    });
}

function initRevenueChart() {
    const ctx = document.getElementById('revenueChart');
    if (!ctx) return;

    // Sample data - replace with actual data from your API
    const data = {
        labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
        datasets: [{
            label: 'Monthly Revenue',
            data: [1200, 1900, 1500, 2100, 1800, 2400],
            backgroundColor: [
                'rgba(40, 167, 69, 0.8)',
                'rgba(40, 167, 69, 0.8)',
                'rgba(40, 167, 69, 0.8)',
                'rgba(40, 167, 69, 0.8)',
                'rgba(40, 167, 69, 0.8)',
                'rgba(40, 167, 69, 0.8)'
            ],
            borderColor: [
                'rgb(40, 167, 69)',
                'rgb(40, 167, 69)',
                'rgb(40, 167, 69)',
                'rgb(40, 167, 69)',
                'rgb(40, 167, 69)',
                'rgb(40, 167, 69)'
            ],
            borderWidth: 1
        }]
    };

    new Chart(ctx, {
        type: 'bar',
        data: data,
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: false
                }
            }
        }
    });
}

function setupEventListeners() {
    // Quick action buttons
    const quickActionBtns = document.querySelectorAll('.quick-action-btn');
    quickActionBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const action = this.getAttribute('data-action');
            handleQuickAction(action);
        });
    });

    // Refresh dashboard data
    const refreshBtn = document.getElementById('refreshDashboard');
    if (refreshBtn) {
        refreshBtn.addEventListener('click', () => {
            loadDashboardData();
        });
    }
}

function handleQuickAction(action) {
    switch (action) {
        case 'add-player':
            window.location.href = '/admin/players/new';
            break;
        case 'schedule-activity':
            window.location.href = '/admin/activities/new';
            break;
        case 'process-payment':
            window.location.href = '/admin/payments';
            break;
        case 'send-notification':
            window.location.href = '/admin/notifications';
            break;
        default:
            console.log('Unknown action:', action);
    }
}

// Make functions available globally
window.loadDashboardData = loadDashboardData;
window.handleQuickAction = handleQuickAction;






