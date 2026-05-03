/**
 * User Management SPA Logic
 * 所有涉及 UID 的操作均採用 POST + Request Body，遵循本專案資安規範。
 */

let currentPage = 0;
const pageSize = 15;

// ── CSRF helper ──────────────────────────────────────────────
function getCsrfHeaders() {
  const token = document.querySelector('meta[name="_csrf"]')?.content;
  const header = document.querySelector('meta[name="_csrf_header"]')?.content;
  return token && header ? { [header]: token } : {};
}

// ── API helpers ──────────────────────────────────────────────
async function apiPost(url, body) {
  const res = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getCsrfHeaders() },
    body: JSON.stringify(body),
  });
  if (!res.ok) {
    const msg = await res.text().catch(() => res.statusText);
    throw new Error(msg || `HTTP ${res.status}`);
  }
  return res.status === 204 ? null : res.json();
}

// ── Modal helpers ────────────────────────────────────────────
function openModal(id) {
  document.getElementById(id).classList.add('active');
}
function closeModal(id) {
  document.getElementById(id).classList.remove('active');
  // Clear error messages
  const err = document.querySelector(`#${id} .alert-error`);
  if (err) { err.style.display = 'none'; err.textContent = ''; }
}
function showError(id, msg) {
  const el = document.getElementById(id);
  el.textContent = msg;
  el.style.display = 'block';
}

// ── Role badge renderer ──────────────────────────────────────
function renderRoles(roles) {
  if (!roles || roles.length === 0) return '<span style="color:#64748b">—</span>';
  return roles.map(role => {
    const name = role.replace('ROLE_', '');
    const cls = name === 'USER' ? 'role-user' : name === 'FINANCE_ADMIN' ? 'role-finance' : 'role-org';
    return `<span class="role-badge ${cls}">${name.replace('_', ' ')}</span>`;
  }).join('');
}

// ── Load Users ───────────────────────────────────────────────
async function loadUsers(page = 0) {
  currentPage = page;
  const tbody = document.getElementById('usersTableBody');
  tbody.innerHTML = '<tr><td colspan="5" class="table-empty">Loading...</td></tr>';

  try {
    const data = await apiPost('/api/v1/admin/users/list', { page, size: pageSize });
    renderTable(data.content);
    renderPagination(data.totalPages, data.number);
  } catch (e) {
    tbody.innerHTML = `<tr><td colspan="5" class="table-empty" style="color:#f87171;">Failed to load users: ${e.message}</td></tr>`;
  }
}

function renderTable(users) {
  const tbody = document.getElementById('usersTableBody');
  if (!users || users.length === 0) {
    tbody.innerHTML = '<tr><td colspan="5" class="table-empty">No active users found.</td></tr>';
    return;
  }
  tbody.innerHTML = users.map(u => `
    <tr>
      <td><strong>${escapeHtml(u.username)}</strong></td>
      <td>${renderRoles(u.roles ? [...u.roles] : [])}</td>
      <td>
        <span class="${u.status === 0 ? 'status-active' : 'status-disabled'}" 
              title="${u.disableReason ? 'Reason: ' + escapeHtml(u.disableReason) : ''}">
          ${u.status === 0 ? '● Active' : '○ Disabled'}
        </span>
      </td>
      <td style="color:#94a3b8; font-size:0.8rem;">${u.createdDate ? u.createdDate.substring(0,10) : '—'}</td>
      <td>
        <div class="action-btns">
          <button class="btn btn-sm btn-outline" onclick="openEditModal('${u.uid}')">Edit</button>
          ${u.status === 0 
            ? `<button class="btn btn-sm btn-danger" onclick="openDisableModal('${u.uid}', ${u.version}, '${escapeHtml(u.username)}')">Disable</button>`
            : `<button class="btn btn-sm btn-success" onclick="confirmEnableUser('${u.uid}', ${u.version})">Enable</button>`
          }
        </div>
      </td>
    </tr>
  `).join('');
}

function renderPagination(totalPages, currentPageNum) {
  const ctrl = document.getElementById('paginationControls');
  if (totalPages <= 1) { ctrl.innerHTML = ''; return; }
  let html = `<button ${currentPageNum === 0 ? 'disabled' : ''} onclick="loadUsers(${currentPageNum - 1})">‹ Prev</button>`;
  for (let i = 0; i < totalPages; i++) {
    html += `<button class="${i === currentPageNum ? 'active' : ''}" onclick="loadUsers(${i})">${i + 1}</button>`;
  }
  html += `<button ${currentPageNum === totalPages - 1 ? 'disabled' : ''} onclick="loadUsers(${currentPageNum + 1})">Next ›</button>`;
  ctrl.innerHTML = html;
}

// ── Create User ──────────────────────────────────────────────
function openCreateModal() {
  document.getElementById('newUsername').value = '';
  document.getElementById('newPassword').value = '';
  document.querySelectorAll('#createRolesCheckboxes input').forEach(cb => cb.checked = false);
  openModal('createModal');
}

async function submitCreateUser() {
  const username = document.getElementById('newUsername').value.trim();
  const password = document.getElementById('newPassword').value;
  const roles = [...document.querySelectorAll('#createRolesCheckboxes input:checked')].map(cb => cb.value);

  if (!username) return showError('createError', 'Username is required.');
  if (password.length < 8) return showError('createError', 'Password must be at least 8 characters.');
  if (roles.length === 0) return showError('createError', 'Please select at least one role.');

  try {
    await apiPost('/api/v1/admin/users/create', { username, password, roles });
    closeModal('createModal');
    loadUsers(0);
  } catch (e) {
    showError('createError', e.message);
  }
}

// ── Edit User ────────────────────────────────────────────────
async function openEditModal(uid) {
  try {
    const user = await apiPost('/api/v1/admin/users/details', { uid });
    document.getElementById('editUid').value = user.uid;
    document.getElementById('editVersion').value = user.version !== undefined ? user.version : 0;
    document.getElementById('editUsername').value = user.username;
    document.getElementById('editPassword').value = '';
    // Pre-check the user's current roles
    const currentRoles = user.roles ? [...user.roles] : [];
    document.querySelectorAll('#editRolesCheckboxes input').forEach(cb => {
      cb.checked = currentRoles.includes(cb.value);
    });

    // Fill Audit Information
    document.getElementById('auditUid').textContent = user.uid;
    document.getElementById('auditStatus').textContent = user.status === 0 ? 'Active' : 'Disabled';
    document.getElementById('auditCreatedBy').textContent = user.createdBy || 'System';
    document.getElementById('auditCreatedDate').textContent = user.createdDate ? user.createdDate.replace('T', ' ').substring(0, 19) : '—';
    document.getElementById('auditModifiedBy').textContent = user.lastModifiedBy || '—';
    document.getElementById('auditModifiedDate').textContent = user.lastModifiedDate ? user.lastModifiedDate.replace('T', ' ').substring(0, 19) : '—';
    document.getElementById('auditTxId').textContent = user.txId || '—';
    document.getElementById('auditBatchId').textContent = user.batchId || '—';

    openModal('editModal');
  } catch (e) {
    alert('Failed to load user details: ' + e.message);
  }
}

async function submitUpdateUser() {
  const uid = document.getElementById('editUid').value;
  const version = parseInt(document.getElementById('editVersion').value, 10);
  const newPassword = document.getElementById('editPassword').value || null;
  const roles = [...document.querySelectorAll('#editRolesCheckboxes input:checked')].map(cb => cb.value);

  if (roles.length === 0) return showError('editError', 'Please select at least one role.');

  try {
    await apiPost('/api/v1/admin/users/update', { uid, version, roles, newPassword });
    closeModal('editModal');
    loadUsers(currentPage);
  } catch (e) {
    showError('editError', e.message);
  }
}

// ── Disable User ─────────────────────────────────────────────
function openDisableModal(uid, version, username) {
  document.getElementById('disableUid').value = uid;
  document.getElementById('disableVersion').value = version;
  document.getElementById('disableUsername').textContent = username;
  document.getElementById('disableReason').value = '';
  openModal('disableModal');
}

async function confirmDisableUser() {
  const uid = document.getElementById('disableUid').value;
  const version = parseInt(document.getElementById('disableVersion').value, 10);
  const reason = document.getElementById('disableReason').value.trim();

  if (!reason) return showError('disableError', 'Please provide a reason for disabling the account.');

  try {
    await apiPost('/api/v1/admin/users/disable', { uid, version, reason });
    closeModal('disableModal');
    loadUsers(currentPage);
  } catch (e) {
    showError('disableError', e.message);
  }
}

// ── Enable User ──────────────────────────────────────────────
async function confirmEnableUser(uid, version) {
  if (!confirm('Are you sure you want to re-enable this account?')) return;
  try {
    await apiPost('/api/v1/admin/users/enable', { uid, version });
    loadUsers(currentPage);
  } catch (e) {
    alert('Failed to enable user: ' + e.message);
  }
}

// ── Utilities ────────────────────────────────────────────────
function escapeHtml(str) {
  return String(str).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}

// ── Init ─────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => loadUsers(0));

// Close modals on overlay click
document.querySelectorAll('.modal-overlay').forEach(overlay => {
  overlay.addEventListener('click', e => {
    if (e.target === overlay) closeModal(overlay.id);
  });
});
