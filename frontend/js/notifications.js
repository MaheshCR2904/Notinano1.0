/**
 * NOTINANO - Notifications Module
 * Display notification logs and pending reminders
 */

const Notifications = (() => {
    // Demo notification logs
    const demoLogs = [
        { logId: 1, notificationType: 'email', status: 'sent', recipientAddress: 'user@example.com', responseStatus: 'delivered', sentAt: new Date(Date.now() - 3600000).toISOString(), eventTitle: 'Team Meeting', reminderTime: '1 day before' },
        { logId: 2, notificationType: 'email', status: 'sent', recipientAddress: 'user@example.com', responseStatus: 'delivered', sentAt: new Date(Date.now() - 1800000).toISOString(), eventTitle: 'Team Meeting', reminderTime: '1 hour before' },
        { logId: 3, notificationType: 'whatsapp', status: 'sent', recipientAddress: '+91XXXXXXXXXX', responseStatus: 'delivered', sentAt: new Date(Date.now() - 900000).toISOString(), eventTitle: 'Team Meeting', reminderTime: 'At event time' },
        { logId: 4, notificationType: 'email', status: 'failed', recipientAddress: 'user@example.com', responseStatus: 'bounce', sentAt: new Date(Date.now() - 7200000).toISOString(), eventTitle: 'Birthday Party', reminderTime: '15 min before' },
        { logId: 5, notificationType: 'call', status: 'sent', recipientAddress: '+91XXXXXXXXXX', responseStatus: 'call_answered', sentAt: new Date(Date.now() - 600000).toISOString(), eventTitle: 'Team Meeting', reminderTime: 'After event' },
    ];

    const demoPending = [
        { reminderId: 101, reminderMethod: 'email', scheduledDatetime: new Date(Date.now() + 3600000).toISOString(), eventTitle: 'Birthday Party', reminderTimeBefore: 1440 },
        { reminderId: 102, reminderMethod: 'whatsapp', scheduledDatetime: new Date(Date.now() + 86400000).toISOString(), eventTitle: 'Visit Museum', reminderTimeBefore: 0 },
    ];

    async function loadLogs() {
        try {
            let logs;
            if (API.getToken() === 'demo-token') {
                logs = [...demoLogs];
            } else {
                logs = await API.notifications.getLogs();
            }
            renderLogs(logs || []);
            renderPending(demoPending);
        } catch {
            renderLogs(demoLogs);
            renderPending(demoPending);
        }
    }

    function renderLogs(logs) {
        const container = document.getElementById('notificationLogs');
        if (!container) return;

        if (logs.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-icon">🔔</div>
                    <h4>No notifications yet</h4>
                    <p>Notifications will appear here once your events trigger reminders</p>
                </div>`;
            return;
        }

        const typeIcons = { email: '📧', whatsapp: '💬', call: '📞' };

        container.innerHTML = `
            <div class="table-container">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Type</th>
                            <th>Event</th>
                            <th>Recipient</th>
                            <th>Status</th>
                            <th>Response</th>
                            <th>Sent At</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${logs.map(log => {
                            const sentDate = new Date(log.sentAt);
                            const timeStr = sentDate.toLocaleString([], {
                                month: 'short', day: 'numeric',
                                hour: '2-digit', minute: '2-digit'
                            });
                            return `
                                <tr>
                                    <td>${typeIcons[log.notificationType] || '📌'} ${log.notificationType}</td>
                                    <td><strong>${escapeHtml(log.eventTitle || 'Event')}</strong><br><small style="color:var(--text-muted)">${log.reminderTime || ''}</small></td>
                                    <td style="font-size:0.85rem;color:var(--text-secondary)">${escapeHtml(log.recipientAddress || '-')}</td>
                                    <td><span class="badge badge-${log.status}">${log.status}</span></td>
                                    <td style="font-size:0.85rem">${log.responseStatus || '-'}</td>
                                    <td style="font-size:0.85rem;color:var(--text-muted)">${timeStr}</td>
                                </tr>`;
                        }).join('')}
                    </tbody>
                </table>
            </div>`;
    }

    function renderPending(reminders) {
        const container = document.getElementById('pendingReminders');
        if (!container) return;

        if (reminders.length === 0) {
            container.innerHTML = '<p style="color:var(--text-muted);text-align:center;padding:20px">No pending reminders</p>';
            return;
        }

        const methodIcons = { email: '📧', whatsapp: '💬', call: '📞' };

        container.innerHTML = reminders.map(r => {
            const scheduledDate = new Date(r.scheduledDatetime);
            const timeStr = scheduledDate.toLocaleString([], {
                month: 'short', day: 'numeric',
                hour: '2-digit', minute: '2-digit'
            });
            const timeLabel = r.reminderTimeBefore >= 1440 ? `${r.reminderTimeBefore / 1440} day(s) before`
                : r.reminderTimeBefore >= 60 ? `${r.reminderTimeBefore / 60} hour(s) before`
                : r.reminderTimeBefore > 0 ? `${r.reminderTimeBefore} min before`
                : 'At event time';

            return `
                <div class="event-item glass-card" style="margin-bottom:8px">
                    <div style="font-size:1.3rem">${methodIcons[r.reminderMethod] || '📌'}</div>
                    <div class="event-info">
                        <div class="event-title">${escapeHtml(r.eventTitle || 'Event')}</div>
                        <div class="event-meta">${timeLabel} · via ${r.reminderMethod}</div>
                    </div>
                    <div style="text-align:right">
                        <div style="font-size:0.85rem;color:var(--text-accent)">${timeStr}</div>
                        <span class="badge badge-pending">pending</span>
                    </div>
                </div>`;
        }).join('');
    }

    function escapeHtml(str) {
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    return { loadLogs };
})();
