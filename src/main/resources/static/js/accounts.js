// Modal helpers
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) modal.classList.add('active');
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) modal.classList.remove('active');
}

// Global state
let currentAccounts = [];
let activeAccount = null;

async function loadAccounts() {
    try {
        const response = await fetch('/api/v1/user/accounts');
        if (response.ok) {
            currentAccounts = await response.json();
            updateAccountSelector();
            if (currentAccounts.length > 0 && !activeAccount) {
                activeAccount = currentAccounts[0];
                document.getElementById('accountSelector').value = activeAccount.accountNo;
                onAccountChanged();
            }
        }
    } catch (error) {
        console.error('Failed to load accounts:', error);
    }
}

function updateAccountSelector() {
    const selector = document.getElementById('accountSelector');
    if (!selector) return;
    
    selector.innerHTML = '';
    currentAccounts.forEach(acc => {
        const option = document.createElement('option');
        option.value = acc.accountNo;
        option.textContent = `${acc.accountName} (${acc.currency})`;
        selector.appendChild(option);
    });
}

// On onboarding or manual add
document.getElementById('accountForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const accountName = document.getElementById('newAccountName').value;
    const currency = document.getElementById('newCurrency').value;
    const errorMessage = document.getElementById('accountErrorMessage');
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    
    const headers = { 'Content-Type': 'application/json' };
    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }
    
    try {
        const response = await fetch('/api/v1/user/accounts', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify({ accountName, currency })
        });
        
        if (response.ok) {
            closeModal('accountModal');
            document.getElementById('accountForm').reset();
            await loadAccounts();
        } else {
            errorMessage.textContent = 'Failed to create account.';
            errorMessage.style.display = 'block';
        }
    } catch (error) {
        errorMessage.textContent = 'An error occurred.';
        errorMessage.style.display = 'block';
    }
});

document.getElementById('accountSelector')?.addEventListener('change', (e) => {
    activeAccount = currentAccounts.find(acc => acc.accountNo === e.target.value);
    onAccountChanged();
});

function onAccountChanged() {
    if (activeAccount) {
        // Shared currency for transactions
        const currencyInputs = document.querySelectorAll('input[name="currency"]');
        currencyInputs.forEach(input => input.value = activeAccount.currency);
        
        // Load balance and transactions
        if (typeof loadBalance === 'function') loadBalance();
        if (typeof loadTransactions === 'function') loadTransactions();
        if (typeof loadStatistics === 'function') loadStatistics();
    }
}

// Initial load
document.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('accountSelector')) {
        loadAccounts();
    }
});
