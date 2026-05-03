/**
 * Admin Account Management JS
 */

const CSRF_TOKEN = document.querySelector('meta[name="_csrf"]').getAttribute('content');
const CSRF_HEADER = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

let currentTab = 'accounts';
let accountsPage = 0;
let transactionsPage = 0;
const pageSize = 10;

document.addEventListener('DOMContentLoaded', () => {
    loadAccounts(0);
});

function switchTab(tab) {
    currentTab = tab;
    document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    document.querySelectorAll('.tab-content').forEach(content => content.classList.remove('active'));
    
    document.querySelector(`.tab-btn[onclick="switchTab('${tab}')"]`).classList.add('active');
    document.getElementById(`${tab}Tab`).classList.add('active');
    
    if (tab === 'accounts') {
        loadAccounts(accountsPage);
    } else if (tab === 'transactions') {
        loadTransactions(transactionsPage);
    } else if (tab === 'statistics') {
        loadGlobalStatistics();
    }
}

async function loadAccounts(page = 0) {
    accountsPage = page;
    const tbody = document.getElementById('accountsTableBody');
    tbody.innerHTML = '<tr><td colspan="5" style="text-align:center; padding:3rem; color:#94a3b8;">Loading accounts...</td></tr>';

    try {
        const response = await fetch(`/api/v1/admin/accounts?page=${page}&size=${pageSize}`);
        if (!response.ok) throw new Error('Failed to fetch accounts');
        
        const data = await response.json();
        renderAccounts(data);
        renderPagination('accountsPagination', data, loadAccounts);
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="5" class="table-empty" style="color:#f87171;">Error: ${err.message}</td></tr>`;
    }
}

function renderAccounts(data) {
    const tbody = document.getElementById('accountsTableBody');
    if (!data.content || data.content.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="table-empty">No accounts found.</td></tr>';
        return;
    }

    tbody.innerHTML = data.content.map(acc => `
        <tr>
            <td><span class="user-greeting" style="font-size:0.8rem;">${acc.ownerUsername}</span></td>
            <td><strong>${acc.accountName}</strong></td>
            <td><code>${acc.accountNo}</code></td>
            <td>${acc.currency}</td>
            <td><span class="status-badge ${acc.status === 0 ? 'status-active' : 'status-reversed'}">${acc.status === 0 ? 'Active' : 'Disabled'}</span></td>
        </tr>
    `).join('');
}

async function loadTransactions(page = 0) {
    transactionsPage = page;
    const tbody = document.getElementById('transactionsTableBody');
    tbody.innerHTML = '<tr><td colspan="7" style="text-align:center; padding:3rem; color:#94a3b8;">Loading transactions...</td></tr>';

    const accountNo = document.getElementById('filterAccountNo').value;
    const minAmount = document.getElementById('filterMinAmount').value;
    let url = `/api/v1/admin/transactions?page=${page}&size=${pageSize}&sort=transactionDate,desc`;
    if (accountNo) url += `&accountNo=${encodeURIComponent(accountNo)}`;
    if (minAmount) url += `&minAmount=${encodeURIComponent(minAmount)}`;

    try {
        const response = await fetch(url);
        if (!response.ok) throw new Error('Failed to fetch transactions');
        
        const data = await response.json();
        renderTransactions(data);
        renderPagination('transactionsPagination', data, loadTransactions);
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="7" class="table-empty" style="color:#f87171;">Error: ${err.message}</td></tr>`;
    }
}

function renderTransactions(data) {
    const tbody = document.getElementById('transactionsTableBody');
    if (!data.content || data.content.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="table-empty">No transactions found.</td></tr>';
        return;
    }

    tbody.innerHTML = data.content.map(tx => `
        <tr>
            <td style="white-space:nowrap; font-size:0.8rem; color:#94a3b8;">${new Date(tx.transactionDate).toLocaleString()}</td>
            <td><code>${tx.accountNo}</code></td>
            <td title="${tx.txId}"><small>${tx.txId.substring(0, 12)}...</small></td>
            <td class="${tx.amount >= 0 ? 'amount-positive' : 'amount-negative'}" style="font-weight:600;">
                ${tx.amount >= 0 ? '+' : ''}${tx.amount.toFixed(2)} ${tx.currency}
            </td>
            <td>${tx.description || '-'}</td>
            <td><span class="status-badge ${getStatusClass(tx.status)}">${getStatusLabel(tx.status)}</span></td>
            <td>
                <button class="btn btn-sm btn-outline" onclick="viewTxDetails('${tx.uid}')">Details</button>
            </td>
        </tr>
    `).join('');
}

function getStatusClass(status) {
    switch(status) {
        case 0: return 'status-active';
        case 1: return 'status-reversed';
        case 2: return 'status-staging';
        default: return '';
    }
}

function getStatusLabel(status) {
    switch(status) {
        case 0: return 'Active';
        case 1: return 'Reversed';
        case 2: return 'Staging';
        default: return 'Unknown';
    }
}

function renderPagination(containerId, data, loadFn) {
    const container = document.getElementById(containerId);
    if (data.totalPages <= 1) {
        container.innerHTML = '';
        return;
    }

    let html = `
        <button ${data.first ? 'disabled' : ''} onclick="${loadFn.name}(${data.number - 1})">Prev</button>
    `;

    for (let i = 0; i < data.totalPages; i++) {
        if (i === data.number) {
            html += `<button class="active">${i + 1}</button>`;
        } else if (i === 0 || i === data.totalPages - 1 || (i >= data.number - 2 && i <= data.number + 2)) {
            html += `<button onclick="${loadFn.name}(${i})">${i + 1}</button>`;
        } else if (i === data.number - 3 || i === data.number + 3) {
            html += `<span>...</span>`;
        }
    }

    html += `
        <button ${data.last ? 'disabled' : ''} onclick="${loadFn.name}(${data.number + 1})">Next</button>
    `;

    container.innerHTML = html;
}

// Export functionality
async function exportTransactions() {
    const accountNo = document.getElementById('filterAccountNo').value;
    const minAmount = document.getElementById('filterMinAmount').value;
    
    let url = '/api/v1/admin/export?';
    if (accountNo) url += `accountNo=${encodeURIComponent(accountNo)}&`;
    if (minAmount) url += `minAmount=${encodeURIComponent(minAmount)}&`;
    
    // Trigger download
    window.location.href = url;
}

// Search debouncing
let searchTimeout;
function debounceSearch() {
    clearTimeout(searchTimeout);
    searchTimeout = setTimeout(() => {
        if (currentTab === 'transactions') loadTransactions(0);
    }, 500);
}

let globalStatsChartInstance = null;

async function loadGlobalStatistics() {
    const accountNo = document.getElementById('statsAccountNo').value;
    const range = document.getElementById('statsDateRange').value;
    
    let url = '/api/v1/admin/transactions/statistics';
    const params = new URLSearchParams();
    
    if (accountNo) {
        params.append('accountNo', accountNo);
    }
    
    if (range !== 'all') {
        const now = new Date();
        let startDate = new Date();
        if (range === 'weekly') {
            startDate.setDate(now.getDate() - 7);
        } else if (range === 'monthly') {
            startDate.setMonth(now.getMonth() - 1);
        } else if (range === 'yearly') {
            startDate.setFullYear(now.getFullYear() - 1);
        }
        params.append('startDate', startDate.toISOString());
        params.append('endDate', now.toISOString());
    }
    
    if (params.toString()) {
        url += '?' + params.toString();
    }

    try {
        const response = await fetch(url);
        if (!response.ok) throw new Error('Failed to fetch statistics');
        const data = await response.json();
        renderGlobalStatsChart(data);
    } catch (err) {
        console.error(err);
    }
}

function renderGlobalStatsChart(data) {
    const ctx = document.getElementById('globalStatsChart');
    if (!ctx) return;

    if (globalStatsChartInstance) {
        globalStatsChartInstance.destroy();
    }

    globalStatsChartInstance = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['Total Income', 'Total Expense'],
            datasets: [{
                data: [data.totalIncome || 0, data.totalExpense || 0],
                backgroundColor: [
                    'rgba(52, 211, 153, 0.8)',
                    'rgba(248, 113, 113, 0.8)'
                ],
                borderColor: [
                    'rgba(52, 211, 153, 1)',
                    'rgba(248, 113, 113, 1)'
                ],
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: { color: '#e2e8f0' }
                }
            }
        }
    });
}

let statsSearchTimeout;
function debounceStatsSearch() {
    clearTimeout(statsSearchTimeout);
    statsSearchTimeout = setTimeout(() => {
        loadGlobalStatistics();
    }, 500);
}

// View Details (uses the same component as dashboard)
async function viewTxDetails(uid) {
    try {
        const response = await fetch('/api/v1/transactions/details', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                [CSRF_HEADER]: CSRF_TOKEN
            },
            body: JSON.stringify({ uid: uid })
        });
        
        if (!response.ok) throw new Error('Failed to fetch details');
        const tx = await response.json();
        
        // Populate modal (assuming transaction-modals.html is included)
        document.getElementById('viewTxId').textContent = tx.txId;
        document.getElementById('viewAccountNo').textContent = tx.accountNo;
        document.getElementById('viewAmount').textContent = `${tx.amount >= 0 ? '+' : ''}${tx.amount.toFixed(2)} ${tx.currency}`;
        document.getElementById('viewDescription').textContent = tx.description || 'No description';
        document.getElementById('viewStatus').textContent = getStatusLabel(tx.status);
        document.getElementById('viewCreatedBy').textContent = tx.createdBy;
        document.getElementById('viewCreatedDate').textContent = new Date(tx.createdDate).toLocaleString();
        
        openModal('viewTransactionModal');
    } catch (err) {
        alert(err.message);
    }
}

function openModal(id) {
    document.getElementById(id).style.display = 'flex';
}

function closeModal(id) {
    document.getElementById(id).style.display = 'none';
}
