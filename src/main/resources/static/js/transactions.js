async function loadBalance() {
    if (!activeAccount) return;
    try {
        const response = await fetch(`/api/v1/accounts/${activeAccount.accountNo}/balance`);
        if (response.ok) {
            const balance = await response.json();
            const el = document.getElementById('currentBalance');
            if (el) el.textContent = `${activeAccount.currency} ${balance.toFixed(2)}`;
        }
    } catch (error) {
        console.error('Failed to load balance:', error);
    }
}

let statsChartInstance = null;

async function loadStatistics() {
    if (!activeAccount) return;
    
    const range = document.getElementById('dateRangeSelector')?.value || 'all';
    let url = `/api/v1/accounts/${activeAccount.accountNo}/statistics`;
    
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
        url += `?startDate=${startDate.toISOString()}&endDate=${now.toISOString()}`;
    }

    try {
        const response = await fetch(url);
        if (response.ok) {
            const data = await response.json();
            renderStatsChart(data);
        }
    } catch (error) {
        console.error('Failed to load statistics:', error);
    }
}

function renderStatsChart(data) {
    const ctx = document.getElementById('statsChart');
    if (!ctx) return;

    if (statsChartInstance) {
        statsChartInstance.destroy();
    }

    statsChartInstance = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['Income', 'Expense'],
            datasets: [{
                data: [data.totalIncome || 0, data.totalExpense || 0],
                backgroundColor: [
                    'rgba(52, 211, 153, 0.8)', // Green
                    'rgba(248, 113, 113, 0.8)'  // Red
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

async function loadTransactions() {
    if (!activeAccount) return;
    try {
        const response = await fetch(`/api/v1/accounts/${activeAccount.accountNo}/transactions?size=50&sort=transactionDate,desc`);
        if (response.ok) {
            const data = await response.json();
            renderTransactions(data.content);
        }
    } catch (error) {
        console.error('Failed to load transactions:', error);
    }
}

function renderTransactions(transactions) {
    const list = document.getElementById('transactionList');
    if (!list) return;

    if (transactions.length === 0) {
        list.innerHTML = '<div class="empty-state">No recent transactions to display.</div>';
        return;
    }

    let html = `
        <table class="data-table">
            <thead>
                <tr>
                    <th>Date</th>
                    <th>Actions</th>
                    <th>Amount</th>
                    <th>Description</th>
                </tr>
            </thead>
            <tbody>
    `;

    transactions.forEach(tx => {
        const dateObj = new Date(tx.transactionDate || tx.createdDate);
        const date = dateObj.toISOString().split('T')[0];
        const isPositive = tx.amount > 0;
        const statusClass = tx.status === 1 ? 'status-reversed' : '';
        
        html += `
            <tr class="${statusClass}">
                <td>${date}</td>
                <td>
                    ${tx.status === 0 ? `
                        <button class="btn btn-sm btn-outline" onclick="editTransaction('${tx.uid}')">Edit</button>
                        <button class="btn btn-sm btn-outline" onclick="reverseTransaction('${tx.txId}')" style="color: var(--error-color);">Reverse</button>
                    ` : `
                        <button class="btn btn-sm btn-outline" onclick="viewTransaction('${tx.uid}')">View Details</button>
                    `}
                </td>
                <td class="${isPositive ? 'amount-positive' : 'amount-negative'}">
                    ${isPositive ? '+' : ''}${tx.amount.toFixed(2)} ${tx.currency}
                </td>
                <td>${tx.description || '-'}</td>
            </tr>
        `;
    });

    html += '</tbody></table>';
    list.innerHTML = html;
}

function openTransactionModal(type) {
    const badge = document.getElementById('typeBadge');
    if (type === 'deposit') {
        badge.textContent = 'Income / Deposit';
        badge.className = 'badge badge-success';
    } else {
        badge.textContent = 'Expense / Withdraw';
        badge.className = 'badge badge-error';
    }
    
    document.getElementById('transactionType').value = type;
    document.getElementById('modalTitle').textContent = type === 'deposit' ? 'Add Income' : 'Add Expense';
    document.getElementById('transactionUid').value = '';
    document.getElementById('transactionForm').reset();
    document.getElementById('amount').readOnly = false;
    document.getElementById('description').readOnly = false;
    document.getElementById('saveTransactionBtn').style.display = 'block';
    document.getElementById('modalCurrency').value = activeAccount.currency;
    document.getElementById('editMetadata').style.display = 'none';
    document.getElementById('reversalAlert').style.display = 'none';
    openModal('transactionModal');
}

async function viewTransaction(uid) {
    await fetchAndPopulateModal(uid, true);
}

async function editTransaction(uid) {
    await fetchAndPopulateModal(uid, false);
}

async function fetchAndPopulateModal(uid, isViewOnly) {
    try {
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
        
        const headers = { 'Content-Type': 'application/json' };
        if (csrfToken && csrfHeader) {
            headers[csrfHeader] = csrfToken;
        }

        const response = await fetch('/api/v1/transactions/details', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify({ uid: uid })
        });

        if (response.ok) {
            const tx = await response.json();
            const type = tx.amount >= 0 ? 'deposit' : 'withdraw';
            const badge = document.getElementById('typeBadge');
            const reversalAlert = document.getElementById('reversalAlert');
            
            // Set Badge and Alert
            reversalAlert.style.display = isViewOnly ? 'block' : 'none';
            
            if (isViewOnly) {
                badge.textContent = 'Reversed / View Only';
                badge.className = 'badge';
            } else if (tx.amount >= 0) {
                badge.textContent = 'Income / Deposit';
                badge.className = 'badge badge-success';
            } else {
                badge.textContent = 'Expense / Withdraw';
                badge.className = 'badge badge-error';
            }
            
            // Set Modal State
            document.getElementById('transactionType').value = type;
            document.getElementById('modalTitle').textContent = isViewOnly ? 'Transaction Details' : 'Edit Transaction';
            document.getElementById('transactionUid').value = isViewOnly ? '' : tx.uid;
            document.getElementById('transactionVersion').value = tx.version;
            
            const amountInput = document.getElementById('amount');
            const descInput = document.getElementById('description');
            const saveBtn = document.getElementById('saveTransactionBtn');
            
            amountInput.value = Math.abs(tx.amount);
            amountInput.readOnly = isViewOnly;
            
            descInput.value = tx.description || '';
            descInput.readOnly = isViewOnly;
            
            document.getElementById('modalCurrency').value = tx.currency;
            saveBtn.style.display = isViewOnly ? 'none' : 'block';
            
            // Populate Metadata
            document.getElementById('editMetadata').style.display = 'block';
            document.getElementById('metaTxId').textContent = tx.txId;
            document.getElementById('metaStatus').textContent = tx.status === 0 ? 'Active' : 'Reversed';
            document.getElementById('metaBatchId').textContent = tx.batchId || 'N/A';
            document.getElementById('metaTxDate').textContent = tx.transactionDate ? tx.transactionDate.split('T')[0] : 'N/A';
            document.getElementById('metaCreatedBy').textContent = tx.createdBy || 'System';
            document.getElementById('metaCreatedDate').textContent = tx.createdDate ? tx.createdDate.replace('T', ' ').substring(0, 19) : 'N/A';
            document.getElementById('metaModifiedBy').textContent = tx.lastModifiedBy || '-';
            document.getElementById('metaModifiedDate').textContent = tx.lastModifiedDate ? tx.lastModifiedDate.replace('T', ' ').substring(0, 19) : 'N/A';

            openModal('transactionModal');
        } else {
            alert('Could not fetch the latest transaction data.');
        }
    } catch (error) {
        console.error('Error fetching transaction:', error);
        alert('An error occurred.');
    }
}

document.getElementById('transactionForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const uid = document.getElementById('transactionUid').value;
    const type = document.getElementById('transactionType').value;
    // Automatically use absolute value to prevent validation errors on Add Expense
    const amountInput = Math.abs(parseFloat(document.getElementById('amount').value));
    const description = document.getElementById('description').value;
    const currency = activeAccount.currency;
    
    let url = `/api/v1/transactions/${activeAccount.accountNo}/${type}`;
    let method = 'POST';
    let body = { amount: amountInput, currency, description };

    if (uid) {
        url = `/api/v1/transactions/${uid}`;
        method = 'PUT';
        const version = document.getElementById('transactionVersion').value;
        const currency = document.getElementById('modalCurrency').value;
        // AtomicUpdateRequest requires POSITIVE amount and valid version/currency
        body = { 
            amount: amountInput, 
            currency: currency,
            description: description,
            version: parseInt(version)
        };
    }

    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    
    const headers = { 'Content-Type': 'application/json' };
    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }

    try {
        const response = await fetch(url, {
            method: method,
            headers: headers,
            body: JSON.stringify(body)
        });

        if (response.ok) {
            closeModal('transactionModal');
            loadBalance();
            loadTransactions();
        } else {
            const errData = await response.json().catch(() => ({}));
            const errMsg = errData.message || 'Operation failed. Please check your inputs.';
            alert(errMsg);
        }
    } catch (error) {
        alert('An error occurred.');
    }
});

async function reverseTransaction(txId) {
    if (!confirm('Are you sure you want to reverse this transaction? This cannot be undone.')) return;
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    
    const headers = {};
    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }

    try {
        const response = await fetch(`/api/v1/transactions/tx/${txId}`, { 
            method: 'DELETE',
            headers: headers
        });
        if (response.ok) {
            loadBalance();
            loadTransactions();
        } else {
            alert('Reversal failed.');
        }
    } catch (error) {
        alert('An error occurred.');
    }
}

document.getElementById('transferForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const toAccount = document.getElementById('toAccount').value;
    const amount = Math.abs(parseFloat(document.getElementById('transferAmount').value));
    const currency = activeAccount.currency;

    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    
    const headers = { 'Content-Type': 'application/json' };
    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }

    try {
        const response = await fetch(`/api/v1/transactions/${activeAccount.accountNo}/transfer`, {
            method: 'POST',
            headers: headers,
            body: JSON.stringify({ toAccount, amount, currency })
        });

        if (response.ok) {
            closeModal('transferModal');
            document.getElementById('transferForm').reset();
            loadBalance();
            loadTransactions();
        } else {
            const errData = await response.json().catch(() => ({}));
            const errMsg = errData.message || 'Transfer failed. Please check your inputs.';
            alert(errMsg);
        }
    } catch (error) {
        alert('An error occurred.');
    }
});

async function uploadExcel(input) {
    if (!input.files || input.files.length === 0) return;
    
    const file = input.files[0];
    const formData = new FormData();
    formData.append('file', file);
    
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    
    const headers = {};
    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }

    // Show loading state
    openModal('batchImportModal');
    document.getElementById('batchImportStatus').textContent = 'Uploading and parsing Excel...';
    document.getElementById('batchImportDetails').textContent = '';
    document.getElementById('batchWarnings').style.display = 'none';

    try {
        const response = await fetch('/api/v1/transactions/import', {
            method: 'POST',
            headers: headers,
            body: formData
        });

        if (response.ok) {
            const data = await response.json();
            document.getElementById('currentBatchId').value = data.batchId;
            document.getElementById('batchImportStatus').textContent = 'Staging Successful!';
            document.getElementById('batchImportDetails').textContent = `Found ${data.recordsStaged} records in the file. Would you like to commit these transactions atomically?`;
            
            if (data.warnings && data.warnings.length > 0) {
                const list = document.getElementById('warningList');
                list.innerHTML = '';
                data.warnings.forEach(w => {
                    const li = document.createElement('li');
                    li.textContent = w;
                    list.appendChild(li);
                });
                document.getElementById('batchWarnings').style.display = 'block';
            }
        } else {
            const error = await response.text();
            alert('Import failed: ' + error);
            closeModal('batchImportModal');
        }
    } catch (error) {
        alert('An error occurred during upload.');
        closeModal('batchImportModal');
    } finally {
        input.value = ''; // Reset file input
    }
}

async function commitBatch() {
    const batchId = document.getElementById('currentBatchId').value;
    if (!batchId) return;

    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    
    const headers = { 'Content-Type': 'application/json' };
    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }

    try {
        const response = await fetch(`/api/v1/transactions/import/${batchId}/commit`, {
            method: 'POST',
            headers: headers,
            body: JSON.stringify({ batchId })
        });

        if (response.ok) {
            alert('Batch committed successfully!');
            closeModal('batchImportModal');
            loadBalance();
            loadTransactions();
        } else {
            alert('Commit failed.');
        }
    } catch (error) {
        alert('An error occurred during commit.');
    }
}

async function cancelBatch() {
    const batchId = document.getElementById('currentBatchId').value;
    if (!batchId) {
        closeModal('batchImportModal');
        return;
    }

    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    
    const headers = {};
    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }

    try {
        const response = await fetch(`/api/v1/transactions/import/${batchId}`, {
            method: 'DELETE',
            headers: headers
        });

        if (response.ok) {
            closeModal('batchImportModal');
        } else {
            alert('Rollback failed on server, but modal closed.');
            closeModal('batchImportModal');
        }
    } catch (error) {
        closeModal('batchImportModal');
    }
}
