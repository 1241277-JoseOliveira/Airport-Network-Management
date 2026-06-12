/**
 * Core AJAX logic for AlSafe Remote Accesses Dashboard
 */

function fetchLogs() {
    fetch('/api/logs')
        .then(response => {
            if (!response.ok) throw new Error('Network response was not ok');
            return response.json();
        })
        .then(data => {
            const tbody = document.querySelector('#logsTable tbody');
            if (!tbody) return;
            
            tbody.innerHTML = ''; // Clear current
            
            if (data.length === 0) {
                tbody.innerHTML = '<tr><td colspan="6" class="empty">No logs recorded yet.</td></tr>';
                return;
            }
            
            // Sort by timestamp descending
            data.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
            
            data.forEach(log => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${escapeHtml(log.timestamp)}</td>
                    <td><span class="badge ${log.action.toLowerCase()}">${escapeHtml(log.action)}</span></td>
                    <td>${escapeHtml(log.username)}</td>
                    <td>${escapeHtml(log.ipAddress)}</td>
                    <td>${log.port}</td>
                    <td><span class="badge service">${escapeHtml(log.service)}</span></td>
                `;
                tbody.appendChild(tr);
            });
        })
        .catch(error => {
            console.error('Error fetching logs:', error);
            const tbody = document.querySelector('#logsTable tbody');
            if (tbody) {
                tbody.innerHTML = '<tr><td colspan="6" class="error">Failed to load data. Retrying...</td></tr>';
            }
        });
}

function fetchActiveUsers() {
    fetch('/api/active-users')
        .then(response => {
            if (!response.ok) throw new Error('Network response was not ok');
            return response.json();
        })
        .then(data => {
            const tbody = document.querySelector('#activeUsersTable tbody');
            if (!tbody) return;
            
            tbody.innerHTML = ''; // Clear current
            
            if (data.length === 0) {
                tbody.innerHTML = '<tr><td colspan="5" class="empty">No active users at the moment.</td></tr>';
                return;
            }
            
            data.forEach(user => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td><strong>${escapeHtml(user.username)}</strong></td>
                    <td>${escapeHtml(user.ipAddress)}</td>
                    <td>${user.port}</td>
                    <td><span class="badge service">${escapeHtml(user.service)}</span></td>
                    <td>${escapeHtml(user.lastLoginTimestamp)}</td>
                `;
                tbody.appendChild(tr);
            });
        })
        .catch(error => {
            console.error('Error fetching active users:', error);
            const tbody = document.querySelector('#activeUsersTable tbody');
            if (tbody) {
                tbody.innerHTML = '<tr><td colspan="5" class="error">Failed to load data. Retrying...</td></tr>';
            }
        });
}

function escapeHtml(unsafe) {
    if (!unsafe) return '';
    return unsafe
         .replace(/&/g, "&amp;")
         .replace(/</g, "&lt;")
         .replace(/>/g, "&gt;")
         .replace(/"/g, "&quot;")
         .replace(/'/g, "&#039;");
}
