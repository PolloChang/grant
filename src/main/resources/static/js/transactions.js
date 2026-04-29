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

async function loadTransactions() {
    if (!activeAccount) return;
    try {
        const response = await fetch(`/api/v1/accounts/${activeAccount.accountNo}/transactions?size=50&sort=createdDate,desc`);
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
                    <th>Description</th>
                    <th>Amount</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
    `;

    transactions.forEach(tx => {
        const date = new Date(tx.createdDate).toLocaleDateString();
        const isPositive = tx.amount > 0;
        const statusClass = tx.status === 1 ? 'status-reversed' : '';
        
        html += `
            <tr class="${statusClass}">
                <td>${date}</td>
                <td>${tx.description || '-'}</td>
                <td class="${isPositive ? 'amount-positive' : 'amount-negative'}">
                    ${isPositive ? '+' : ''}${tx.amount.toFixed(2)} ${tx.currency}
                </td>
                <td>
                    ${tx.status === 0 ? `
                        <button class="btn btn-sm btn-outline" onclick="editTransaction('${tx.uid}', ${tx.amount}, '${tx.description || ''}')">Edit</button>
                        <button class="btn btn-sm btn-outline" onclick="reverseTransaction('${tx.txId}')" style="color: var(--error-color);">Reverse</button>
                    ` : '<span class="badge">Reversed</span>'}
                </td>
            </tr>
        `;
    });

    html += '</tbody></table>';
    list.innerHTML = html;
}

function openTransactionModal(type) {
    document.getElementById('transactionType').value = type;
    document.getElementById('modalTitle').textContent = type === 'deposit' ? 'Add Income' : 'Add Expense';
    document.getElementById('transactionUid').value = '';
    document.getElementById('transactionForm').reset();
    document.getElementById('modalCurrency').value = activeAccount.currency;
    openModal('transactionModal');
}

function editTransaction(uid, amount, description) {
    const type = amount >= 0 ? 'deposit' : 'withdraw';
    document.getElementById('transactionType').value = type;
    document.getElementById('modalTitle').textContent = 'Edit Transaction';
    document.getElementById('transactionUid').value = uid;
    document.getElementById('amount').value = Math.abs(amount);
    document.getElementById('description').value = description;
    document.getElementById('modalCurrency').value = activeAccount.currency;
    openModal('transactionModal');
}

document.getElementById('transactionForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const uid = document.getElementById('transactionUid').value;
    const type = document.getElementById('transactionType').value;
    const amountInput = parseFloat(document.getElementById('amount').value);
    const description = document.getElementById('description').value;
    const currency = activeAccount.currency;
    
    let url = `/api/v1/transactions/${activeAccount.accountNo}/${type}`;
    let method = 'POST';
    let body = { amount: amountInput, currency, description };

    if (uid) {
        url = `/api/v1/transactions/${uid}`;
        method = 'PUT';
        // Atomic update requires correct sign
        const finalAmount = type === 'withdraw' ? -Math.abs(amountInput) : Math.abs(amountInput);
        body = { amount: finalAmount, description };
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
            alert('Operation failed. Please check your inputs.');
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
    const amount = parseFloat(document.getElementById('transferAmount').value);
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
            alert('Transfer failed. Please check the recipient account number.');
        }
    } catch (error) {
        alert('An error occurred.');
    }
});
