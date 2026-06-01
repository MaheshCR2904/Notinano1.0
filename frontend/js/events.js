/**
 * NOTINANO - Events, Routines & Notes Management
 * Dashboard UI logic for CRUD operations
 */

const Events = (() => {
    // In-memory store (demo mode)
    let demoEvents = [
        { eventId: 1, eventTitle: 'Team Meeting', eventDescription: 'Weekly sync with the team', eventType: 'daily_event', eventDatetime: getTodayAt(14, 0), isRecurring: true, recurrenceType: 'weekly' },
        { eventId: 2, eventTitle: 'Birthday Party', eventDescription: 'Sarah\'s birthday celebration', eventType: 'special_moment', eventDatetime: getTomorrowAt(18, 0), isRecurring: false },
        { eventId: 3, eventTitle: 'Visit Museum', eventDescription: 'Modern art exhibition', eventType: 'place_visit', eventDatetime: getTomorrowAt(10, 0), isRecurring: false },
    ];
    let demoRoutines = [
        { routineId: 1, routineName: 'Morning Workout', routineTime: '06:30', isFixedSchedule: true, daysOfWeek: 'MON,TUE,WED,THU,FRI', description: '30 min exercise routine' },
        { routineId: 2, routineName: 'Code Review', routineTime: '10:00', isFixedSchedule: true, daysOfWeek: 'MON,WED,FRI', description: 'Review pull requests' },
        { routineId: 3, routineName: 'Lunch Break', routineTime: '12:30', flexibleEndTime: '13:30', isFixedSchedule: false, daysOfWeek: 'MON,TUE,WED,THU,FRI', description: 'Lunch and rest' },
    ];
    let demoNotes = [
        { noteId: 1, noteDate: new Date().toISOString().split('T')[0], noteContent: 'Had a productive meeting about the new project timeline. Need to follow up with the design team tomorrow.' },
        { noteId: 2, noteDate: getYesterday(), noteContent: 'Completed the API integration. Fixed 3 bugs in the notification system.' },
    ];
    let nextId = 100;

    function getTodayAt(h, m) {
        const d = new Date(); d.setHours(h, m, 0, 0);
        return d.toISOString().slice(0, 16);
    }
    function getTomorrowAt(h, m) {
        const d = new Date(); d.setDate(d.getDate() + 1); d.setHours(h, m, 0, 0);
        return d.toISOString().slice(0, 16);
    }
    function getYesterday() {
        const d = new Date(); d.setDate(d.getDate() - 1);
        return d.toISOString().split('T')[0];
    }

    // ================== EVENTS ==================

    async function loadEvents(filter = null) {
        try {
            let events;
            if (API.getToken() === 'demo-token') {
                events = filter ? demoEvents.filter(e => e.eventType === filter) : [...demoEvents];
            } else {
                events = filter ? await API.events.getByType(filter) : await API.events.getAll();
            }
            renderEvents(events || []);
        } catch {
            renderEvents(demoEvents);
        }
    }

    function renderEvents(events) {
        const container = document.getElementById('eventsList');
        if (!container) return;

        if (events.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-icon">📅</div>
                    <h4>No events yet</h4>
                    <p>Create your first event to get started</p>
                    <button class="btn btn-primary" onclick="Events.openEventModal()">+ Create Event</button>
                </div>`;
            return;
        }

        container.innerHTML = events.map(event => {
            const dt = new Date(event.eventDatetime);
            const time = dt.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
            const date = dt.toLocaleDateString([], { month: 'short', day: 'numeric' });
            const typeLabel = event.eventType.replace('_', ' ');
            
            return `
                <div class="event-item glass-card" data-id="${event.eventId}">
                    <div class="event-time">${time}<br><small style="color:var(--text-muted);font-weight:400;font-size:0.75rem">${date}</small></div>
                    <div class="event-dot ${event.eventType}"></div>
                    <div class="event-info">
                        <div class="event-title">${escapeHtml(event.eventTitle)}</div>
                        <div class="event-meta">
                            <span class="badge badge-${event.eventType}">${typeLabel}</span>
                            ${event.isRecurring ? '<span class="badge badge-daily_note">🔄 recurring</span>' : ''}
                        </div>
                    </div>
                    <div class="event-actions">
                        <button class="btn btn-ghost btn-icon" onclick="Events.openEventModal(${event.eventId})" title="Edit">✏️</button>
                        <button class="btn btn-ghost btn-icon" onclick="Events.deleteEvent(${event.eventId})" title="Delete">🗑️</button>
                    </div>
                </div>`;
        }).join('');
    }

    function openEventModal(eventId = null) {
        const modal = document.getElementById('eventModal');
        const form = document.getElementById('eventForm');
        const title = document.getElementById('eventModalTitle');
        
        form.reset();
        document.getElementById('eventRecurrenceFields').style.display = 'none';

        if (eventId) {
            title.textContent = 'Edit Event';
            const event = demoEvents.find(e => e.eventId === eventId);
            if (event) {
                document.getElementById('eventId').value = event.eventId;
                document.getElementById('eventTitle').value = event.eventTitle;
                document.getElementById('eventDescription').value = event.eventDescription || '';
                document.getElementById('eventType').value = event.eventType;
                document.getElementById('eventDatetime').value = event.eventDatetime;
                document.getElementById('eventRecurring').checked = event.isRecurring;
                if (event.isRecurring) {
                    document.getElementById('eventRecurrenceFields').style.display = 'block';
                    document.getElementById('eventRecurrenceType').value = event.recurrenceType || '';
                }
            }
        } else {
            title.textContent = 'Create Event';
            document.getElementById('eventId').value = '';
        }

        modal.classList.add('active');
    }

    async function saveEvent(e) {
        e.preventDefault();
        const id = document.getElementById('eventId').value;
        const data = {
            eventTitle: document.getElementById('eventTitle').value,
            eventDescription: document.getElementById('eventDescription').value,
            eventType: document.getElementById('eventType').value,
            eventDatetime: document.getElementById('eventDatetime').value,
            isRecurring: document.getElementById('eventRecurring').checked,
            recurrenceType: document.getElementById('eventRecurrenceType').value || null,
        };

        try {
            if (API.getToken() === 'demo-token') {
                if (id) {
                    const idx = demoEvents.findIndex(e => e.eventId == id);
                    if (idx !== -1) demoEvents[idx] = { ...demoEvents[idx], ...data };
                } else {
                    demoEvents.push({ eventId: nextId++, ...data });
                }
            } else {
                if (id) {
                    await API.events.update(id, data);
                } else {
                    await API.events.create(data);
                }
            }
            closeModal('eventModal');
            loadEvents();
            updateDashboardStats();
            Auth.showToast(id ? 'Event updated!' : 'Event created!', 'success');
        } catch (error) {
            Auth.showToast(error.message, 'error');
        }
    }

    async function deleteEvent(eventId) {
        if (!confirm('Delete this event?')) return;
        try {
            if (API.getToken() === 'demo-token') {
                demoEvents = demoEvents.filter(e => e.eventId !== eventId);
            } else {
                await API.events.delete(eventId);
            }
            loadEvents();
            updateDashboardStats();
            Auth.showToast('Event deleted', 'success');
        } catch (error) {
            Auth.showToast(error.message, 'error');
        }
    }

    // ================== ROUTINES ==================

    async function loadRoutines() {
        try {
            let routines;
            if (API.getToken() === 'demo-token') {
                routines = [...demoRoutines];
            } else {
                routines = await API.routines.getAll();
            }
            renderRoutines(routines || []);
        } catch {
            renderRoutines(demoRoutines);
        }
    }

    function renderRoutines(routines) {
        const container = document.getElementById('routinesList');
        if (!container) return;

        if (routines.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-icon">⏰</div>
                    <h4>No routines yet</h4>
                    <p>Set up your daily routine schedule</p>
                    <button class="btn btn-primary" onclick="Events.openRoutineModal()">+ Add Routine</button>
                </div>`;
            return;
        }

        const allDays = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN'];

        container.innerHTML = routines.map(routine => {
            const activeDays = routine.daysOfWeek ? routine.daysOfWeek.split(',') : [];
            const daysHtml = allDays.map(d => 
                `<div class="day-chip ${activeDays.includes(d) ? 'active' : ''}">${d.charAt(0)}</div>`
            ).join('');

            return `
                <div class="routine-card glass-card" data-id="${routine.routineId}">
                    <div style="display:flex;justify-content:space-between;align-items:start">
                        <div class="routine-time">${formatTime(routine.routineTime)}${routine.flexibleEndTime ? ' - ' + formatTime(routine.flexibleEndTime) : ''}</div>
                        <div style="display:flex;gap:4px">
                            <button class="btn btn-ghost btn-icon btn-sm" onclick="Events.openRoutineModal(${routine.routineId})">✏️</button>
                            <button class="btn btn-ghost btn-icon btn-sm" onclick="Events.deleteRoutine(${routine.routineId})">🗑️</button>
                        </div>
                    </div>
                    <div class="routine-name">${escapeHtml(routine.routineName)}</div>
                    <div style="color:var(--text-muted);font-size:0.85rem;margin-top:4px">${escapeHtml(routine.description || '')}</div>
                    <div class="routine-days">${daysHtml}</div>
                </div>`;
        }).join('');
    }

    function openRoutineModal(routineId = null) {
        const modal = document.getElementById('routineModal');
        const form = document.getElementById('routineForm');
        const title = document.getElementById('routineModalTitle');

        form.reset();
        document.querySelectorAll('#routineForm .day-toggle').forEach(cb => cb.checked = false);

        if (routineId) {
            title.textContent = 'Edit Routine';
            const routine = demoRoutines.find(r => r.routineId === routineId);
            if (routine) {
                document.getElementById('routineId').value = routine.routineId;
                document.getElementById('routineName').value = routine.routineName;
                document.getElementById('routineTime').value = routine.routineTime;
                document.getElementById('routineDescription').value = routine.description || '';
                document.getElementById('routineFixed').checked = routine.isFixedSchedule;
                if (routine.flexibleEndTime) {
                    document.getElementById('routineEndTime').value = routine.flexibleEndTime;
                }
                if (routine.daysOfWeek) {
                    routine.daysOfWeek.split(',').forEach(d => {
                        const cb = document.querySelector(`#routineForm .day-toggle[value="${d}"]`);
                        if (cb) cb.checked = true;
                    });
                }
            }
        } else {
            title.textContent = 'Add Routine';
            document.getElementById('routineId').value = '';
        }

        modal.classList.add('active');
    }

    async function saveRoutine(e) {
        e.preventDefault();
        const id = document.getElementById('routineId').value;
        const selectedDays = Array.from(document.querySelectorAll('#routineForm .day-toggle:checked')).map(cb => cb.value);

        const data = {
            routineName: document.getElementById('routineName').value,
            routineTime: document.getElementById('routineTime').value,
            isFixedSchedule: document.getElementById('routineFixed').checked,
            flexibleEndTime: document.getElementById('routineEndTime').value || null,
            daysOfWeek: selectedDays.join(','),
            description: document.getElementById('routineDescription').value,
        };

        try {
            if (API.getToken() === 'demo-token') {
                if (id) {
                    const idx = demoRoutines.findIndex(r => r.routineId == id);
                    if (idx !== -1) demoRoutines[idx] = { ...demoRoutines[idx], ...data };
                } else {
                    demoRoutines.push({ routineId: nextId++, ...data });
                }
            } else {
                if (id) await API.routines.update(id, data);
                else await API.routines.create(data);
            }
            closeModal('routineModal');
            loadRoutines();
            Auth.showToast(id ? 'Routine updated!' : 'Routine added!', 'success');
        } catch (error) {
            Auth.showToast(error.message, 'error');
        }
    }

    async function deleteRoutine(routineId) {
        if (!confirm('Delete this routine?')) return;
        try {
            if (API.getToken() === 'demo-token') {
                demoRoutines = demoRoutines.filter(r => r.routineId !== routineId);
            } else {
                await API.routines.delete(routineId);
            }
            loadRoutines();
            Auth.showToast('Routine deleted', 'success');
        } catch (error) {
            Auth.showToast(error.message, 'error');
        }
    }

    // ================== NOTES ==================

    async function loadNotes() {
        try {
            let notes;
            if (API.getToken() === 'demo-token') {
                notes = [...demoNotes];
            } else {
                notes = await API.notes.getAll();
            }
            renderNotes(notes || []);
        } catch {
            renderNotes(demoNotes);
        }
    }

    function renderNotes(notes) {
        const container = document.getElementById('notesList');
        if (!container) return;

        if (notes.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-icon">📝</div>
                    <h4>No notes yet</h4>
                    <p>Start writing your daily notes</p>
                    <button class="btn btn-primary" onclick="Events.openNoteModal()">+ New Note</button>
                </div>`;
            return;
        }

        container.innerHTML = notes.map(note => {
            const date = new Date(note.noteDate + 'T00:00:00');
            const dateStr = date.toLocaleDateString([], { weekday: 'short', month: 'short', day: 'numeric', year: 'numeric' });
            return `
                <div class="note-card glass-card" data-id="${note.noteId}" onclick="Events.openNoteModal(${note.noteId})">
                    <div class="note-date">📝 ${dateStr}</div>
                    <div class="note-content">${escapeHtml(note.noteContent || '')}</div>
                    <div style="margin-top:12px;display:flex;justify-content:flex-end">
                        <button class="btn btn-ghost btn-sm" onclick="event.stopPropagation();Events.deleteNote(${note.noteId})">🗑️ Delete</button>
                    </div>
                </div>`;
        }).join('');
    }

    function openNoteModal(noteId = null) {
        const modal = document.getElementById('noteModal');
        const form = document.getElementById('noteForm');
        const title = document.getElementById('noteModalTitle');

        form.reset();

        if (noteId) {
            title.textContent = 'Edit Note';
            const note = demoNotes.find(n => n.noteId === noteId);
            if (note) {
                document.getElementById('noteIdField').value = note.noteId;
                document.getElementById('noteDate').value = note.noteDate;
                document.getElementById('noteContent').value = note.noteContent;
            }
        } else {
            title.textContent = 'New Note';
            document.getElementById('noteIdField').value = '';
            document.getElementById('noteDate').value = new Date().toISOString().split('T')[0];
        }

        modal.classList.add('active');
    }

    async function saveNote(e) {
        e.preventDefault();
        const id = document.getElementById('noteIdField').value;
        const data = {
            noteDate: document.getElementById('noteDate').value,
            noteContent: document.getElementById('noteContent').value,
        };

        try {
            if (API.getToken() === 'demo-token') {
                if (id) {
                    const idx = demoNotes.findIndex(n => n.noteId == id);
                    if (idx !== -1) demoNotes[idx] = { ...demoNotes[idx], ...data };
                } else {
                    demoNotes.push({ noteId: nextId++, ...data });
                }
            } else {
                if (id) await API.notes.update(id, data);
                else await API.notes.create(data);
            }
            closeModal('noteModal');
            loadNotes();
            Auth.showToast(id ? 'Note updated!' : 'Note saved!', 'success');
        } catch (error) {
            Auth.showToast(error.message, 'error');
        }
    }

    async function deleteNote(noteId) {
        if (!confirm('Delete this note?')) return;
        try {
            if (API.getToken() === 'demo-token') {
                demoNotes = demoNotes.filter(n => n.noteId !== noteId);
            } else {
                await API.notes.delete(noteId);
            }
            loadNotes();
            Auth.showToast('Note deleted', 'success');
        } catch (error) {
            Auth.showToast(error.message, 'error');
        }
    }

    // ================== DASHBOARD ==================

    function updateDashboardStats() {
        const totalEl = document.getElementById('statTotalEvents');
        const upcomingEl = document.getElementById('statUpcoming');
        const routinesEl = document.getElementById('statRoutines');
        const notesEl = document.getElementById('statNotes');

        if (totalEl) totalEl.textContent = demoEvents.length;
        if (upcomingEl) {
            const now = new Date();
            const upcoming = demoEvents.filter(e => new Date(e.eventDatetime) > now).length;
            upcomingEl.textContent = upcoming;
        }
        if (routinesEl) routinesEl.textContent = demoRoutines.length;
        if (notesEl) notesEl.textContent = demoNotes.length;
    }

    function loadTodayEvents() {
        const container = document.getElementById('todayEvents');
        if (!container) return;

        const today = new Date().toISOString().split('T')[0];
        const todayEvents = demoEvents.filter(e => e.eventDatetime.startsWith(today));

        if (todayEvents.length === 0) {
            container.innerHTML = '<div class="empty-state" style="padding:24px"><p style="color:var(--text-muted)">No events today 🎉</p></div>';
            return;
        }

        container.innerHTML = todayEvents.map(event => {
            const dt = new Date(event.eventDatetime);
            const time = dt.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
            return `
                <div class="event-item" style="padding:12px 0;border-bottom:1px solid var(--border-subtle)">
                    <div class="event-time" style="min-width:60px;font-size:0.85rem">${time}</div>
                    <div class="event-dot ${event.eventType}"></div>
                    <div class="event-info">
                        <div class="event-title" style="font-size:0.9rem">${escapeHtml(event.eventTitle)}</div>
                    </div>
                </div>`;
        }).join('');
    }

    // ================== NAVIGATION ==================

    function switchView(viewName) {
        document.querySelectorAll('.view-section').forEach(s => s.classList.remove('active'));
        document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));

        const view = document.getElementById(`view-${viewName}`);
        const nav = document.querySelector(`.nav-item[data-view="${viewName}"]`);

        if (view) view.classList.add('active');
        if (nav) nav.classList.add('active');

        // Load data for the view
        switch (viewName) {
            case 'dashboard': loadTodayEvents(); updateDashboardStats(); break;
            case 'events': loadEvents(); break;
            case 'routines': loadRoutines(); break;
            case 'notes': loadNotes(); break;
            case 'notifications': Notifications.loadLogs(); break;
        }

        // Update header title
        const header = document.getElementById('viewTitle');
        if (header) {
            const titles = {
                dashboard: '📊 Dashboard',
                events: '📅 Events',
                routines: '⏰ Routines',
                notes: '📝 Daily Notes',
                notifications: '🔔 Notifications',
            };
            header.textContent = titles[viewName] || viewName;
        }
    }

    // ================== HELPERS ==================

    function closeModal(modalId) {
        document.getElementById(modalId)?.classList.remove('active');
    }

    function formatTime(timeStr) {
        if (!timeStr) return '';
        const [h, m] = timeStr.split(':');
        const hour = parseInt(h);
        const ampm = hour >= 12 ? 'PM' : 'AM';
        const h12 = hour % 12 || 12;
        return `${h12}:${m} ${ampm}`;
    }

    function escapeHtml(str) {
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    // Init
    function init() {
        // Set up navigation
        document.querySelectorAll('.nav-item').forEach(item => {
            item.addEventListener('click', () => {
                const view = item.dataset.view;
                if (view) switchView(view);
            });
        });

        // Set up forms
        document.getElementById('eventForm')?.addEventListener('submit', saveEvent);
        document.getElementById('routineForm')?.addEventListener('submit', saveRoutine);
        document.getElementById('noteForm')?.addEventListener('submit', saveNote);

        // Recurring checkbox toggle
        document.getElementById('eventRecurring')?.addEventListener('change', (e) => {
            document.getElementById('eventRecurrenceFields').style.display = e.target.checked ? 'block' : 'none';
        });

        // Close modals on overlay click
        document.querySelectorAll('.modal-overlay').forEach(overlay => {
            overlay.addEventListener('click', (e) => {
                if (e.target === overlay) overlay.classList.remove('active');
            });
        });

        // Mobile menu toggle
        document.getElementById('menuToggle')?.addEventListener('click', () => {
            document.querySelector('.sidebar')?.classList.toggle('open');
            document.querySelector('.sidebar-overlay')?.classList.toggle('active');
        });

        document.querySelector('.sidebar-overlay')?.addEventListener('click', () => {
            document.querySelector('.sidebar')?.classList.remove('open');
            document.querySelector('.sidebar-overlay')?.classList.remove('active');
        });

        // Event type filter tabs
        document.querySelectorAll('.event-filter-tab').forEach(tab => {
            tab.addEventListener('click', () => {
                document.querySelectorAll('.event-filter-tab').forEach(t => t.classList.remove('active'));
                tab.classList.add('active');
                const filter = tab.dataset.filter;
                loadEvents(filter === 'all' ? null : filter);
            });
        });

        // Set user info in sidebar
        const user = API.getUser();
        if (user) {
            const nameEl = document.getElementById('userDisplayName');
            const emailEl = document.getElementById('userDisplayEmail');
            const avatarEl = document.getElementById('userAvatar');
            if (nameEl) nameEl.textContent = user.username;
            if (emailEl) emailEl.textContent = user.email;
            if (avatarEl) avatarEl.textContent = user.username.charAt(0).toUpperCase();
        }

        // Load initial dashboard
        switchView('dashboard');
    }

    return {
        init, loadEvents, loadRoutines, loadNotes,
        openEventModal, saveEvent, deleteEvent,
        openRoutineModal, saveRoutine, deleteRoutine,
        openNoteModal, saveNote, deleteNote,
        switchView, closeModal, updateDashboardStats,
    };
})();
