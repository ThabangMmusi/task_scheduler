const API_URL = '/api/tasks';

// DOM Elements
const taskForm = document.getElementById('task-form');
const btnUndo = document.getElementById('btn-undo');
const btnRedo = document.getElementById('btn-redo');
const btnSearch = document.getElementById('btn-search');
const btnAddTask = document.getElementById('btn-add-task');
const btnExecuteTask = document.getElementById('btn-execute-task');
const searchInput = document.getElementById('search-input');
const tabBtns = document.querySelectorAll('.tab-btn');
const tabContents = document.querySelectorAll('.tab-content');
const searchModal = document.getElementById('search-modal');
const addTaskModal = document.getElementById('add-task-modal');
const closeBtns = document.querySelectorAll('.close-btn, [data-close]');

// State
let priorityTasks = [];
let stackTasks = [];
let logTasks = [];

// Initialize
document.addEventListener('DOMContentLoaded', fetchAllData);

// Fetch Data
async function fetchAllData() {
    try {
        const [prioRes, stackRes, logRes] = await Promise.all([
            fetch(API_URL), // Now returns BST
            fetch(`${API_URL}/stack`),
            fetch(`${API_URL}/log`)
        ]);

        priorityTasks = await prioRes.json();
        stackTasks = await stackRes.json();
        logTasks = await logRes.json();

        renderTasks('list-priority', priorityTasks);
        renderTasks('list-stack', stackTasks);
        renderHistory('list-log', logTasks);
    } catch (error) {
        console.error('Error fetching data:', error);
    }
}

// Render System Log (DLL)
function renderHistory(containerId, logs) {
    const container = document.getElementById(containerId);
    container.innerHTML = '';

    if (logs.length === 0) {
        container.innerHTML = '<p style="color: var(--text-secondary); text-align: center; padding: 2rem;">No system logs found.</p>';
        return;
    }

    // reverse logs to show newest first
    [...logs].reverse().forEach(log => {
        const entry = document.createElement('div');
        entry.className = 'task-card history-card';
        
        let icon = 'info-circle';
        let colorClass = 'badge-status-pending';
        if (log.message.includes('Added')) {
            icon = 'plus-circle';
            colorClass = 'badge-status-progress';
        } else if (log.message.includes('Executed')) {
            icon = 'check-circle';
            colorClass = 'badge-status-completed';
        } else if (log.message.includes('Deleted')) {
            icon = 'trash';
            colorClass = 'badge-priority-high';
        } else if (log.message.includes('Undo') || log.message.includes('Redo')) {
            icon = 'arrow-rotate-left';
        }

        entry.innerHTML = `
            <div class="task-content" style="flex: 1; display: flex; align-items: center; gap: 1rem;">
                <div class="task-badge ${colorClass}" style="width: 40px; height: 40px; display: flex; align-items: center; justify-content: center; border-radius: 50%; font-size: 1.2rem;">
                    <i class="fa-solid fa-${icon}"></i>
                </div>
                <div style="flex: 1;">
                    <h3 class="task-title" style="margin-bottom: 0.25rem;">${log.message}</h3>
                    <p class="task-details" style="font-size: 0.85rem; color: var(--text-secondary);">
                        <i class="fa-regular fa-clock me-1"></i> ${new Date(log.timestamp).toLocaleTimeString()}
                    </p>
                </div>
            </div>
        `;
        container.appendChild(entry);
    });
}

// Render Tasks (BST, Queue, Stack)
function renderTasks(containerId, tasks) {
    const container = document.getElementById(containerId);
    container.innerHTML = '';

    if (tasks.length === 0) {
        container.innerHTML = '<p style="color: var(--text-secondary); text-align: center; padding: 2rem;">No tasks found.</p>';
        return;
    }

    tasks.forEach(task => {
        const card = document.createElement('div');
        card.className = 'task-card';
        
        let prioClass = 'badge-priority-low';
        if (task.priority <= 3) prioClass = 'badge-priority-high';
        else if (task.priority <= 7) prioClass = 'badge-priority-med';

        let statusClass = 'badge-status-pending';
        if (task.status === 'In Progress') statusClass = 'badge-status-progress';
        else if (task.status === 'Completed') statusClass = 'badge-status-completed';

        card.innerHTML = `
            <div class="task-info">
                <h3>${task.title} <span style="font-size: 0.8rem; color: var(--text-secondary);">#${task.taskId}</span></h3>
                <div class="task-meta">
                    <span class="badge ${prioClass}"><i class="fa-solid fa-flag"></i> Priority ${task.priority}</span>
                    <span><i class="fa-regular fa-calendar"></i> ${task.deadline}</span>
                    <span class="badge ${statusClass}">${task.status}</span>
                </div>
            </div>
            <div class="task-actions" style="display: flex; gap: 0.5rem; justify-content: flex-end; align-items: center;">
                <button class="btn btn-icon" style="color: var(--danger);" onclick="deleteTask('${task.taskId}')" title="Delete Task"><i class="fa-solid fa-trash"></i></button>
            </div>
        `;
        container.appendChild(card);
    });
}

// Add Task Modal
btnAddTask.addEventListener('click', () => {
    addTaskModal.style.display = 'flex';
});

// Add Task
taskForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const title = document.getElementById('task-title').value;
    const priority = parseInt(document.getElementById('task-priority').value);
    const deadline = document.getElementById('task-deadline').value;

    const task = { title, priority, deadline, status: 'Pending' };

    try {
        await fetch(API_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(task)
        });
        taskForm.reset();
        document.getElementById('task-priority').value = 5;
        addTaskModal.style.display = 'none';
        fetchAllData();
    } catch (error) {
        console.error('Error adding task:', error);
        showInfoDialog('Error', 'Failed to add task.', 'error');
    }
});

// Delete Task
async function deleteTask(id) {
    try {
        await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
        fetchAllData();
    } catch (error) {
        console.error('Error deleting task:', error);
    }
}

// Toggle Status Removed

// Undo / Redo
btnUndo.addEventListener('click', () => handleHistoryAction('undo'));
btnRedo.addEventListener('click', () => handleHistoryAction('redo'));

// Execute Task
if (btnExecuteTask) {
    btnExecuteTask.addEventListener('click', async () => {
        try {
            const res = await fetch(`${API_URL}/execute`, { method: 'POST' });
            if (res.status === 200) {
                fetchAllData();
            } else {
                showInfoDialog('Notice', 'No tasks to execute.', 'info');
            }
        } catch (error) {
            console.error('Error executing task:', error);
            showInfoDialog('Error', 'Failed to execute task.', 'error');
        }
    });
}

async function handleHistoryAction(action) {
    try {
        const res = await fetch(`${API_URL}/${action}`, { method: 'POST' });
        if (res.status === 200) {
            fetchAllData();
        } else {
            const text = await res.text();
            showInfoDialog('Notice', text, 'info');
        }
    } catch (error) {
        console.error(`Error with ${action}:`, error);
        showInfoDialog('Error', `Failed to perform ${action}.`, 'error');
    }
}

// Search
btnSearch.addEventListener('click', async () => {
    const query = searchInput.value.trim();
    if (!query) return;

    try {
        const res = await fetch(`${API_URL}/${query}`);
        const resultContainer = document.getElementById('search-result-content');
        
        if (res.status === 200) {
            const task = await res.json();
            resultContainer.innerHTML = `
                <div class="task-card" style="margin-top: 1rem;">
                    <div class="task-info">
                        <h3>${task.title} <span style="font-size: 0.8rem; color: var(--text-secondary);">#${task.taskId}</span></h3>
                        <div class="task-meta">
                            <span class="badge badge-priority">Priority ${task.priority}</span>
                            <span>Deadline: ${task.deadline}</span>
                            <span class="badge badge-status">${task.status}</span>
                        </div>
                    </div>
                </div>
            `;
        } else {
            resultContainer.innerHTML = '<p style="color: var(--danger); margin-top: 1rem;">Task not found.</p>';
        }
        searchModal.style.display = 'flex';
    } catch (error) {
        console.error('Search error:', error);
    }
});

// Tabs
tabBtns.forEach(btn => {
    btn.addEventListener('click', () => {
        tabBtns.forEach(b => b.classList.remove('active'));
        tabContents.forEach(c => c.classList.remove('active'));
        
        btn.classList.add('active');
        document.getElementById(btn.dataset.tab).classList.add('active');
    });
});

// Info Dialog Helper (Now uses Toasts)
function showInfoDialog(title, message, type = 'info') {
    const toastContainer = document.getElementById('toast-container');
    if (!toastContainer) return;

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;

    let iconHtml = '<i class="fa-solid fa-circle-info"></i>';
    if (type === 'success') iconHtml = '<i class="fa-solid fa-circle-check"></i>';
    else if (type === 'error') iconHtml = '<i class="fa-solid fa-circle-xmark"></i>';
    else if (type === 'warning') iconHtml = '<i class="fa-solid fa-triangle-exclamation"></i>';

    toast.innerHTML = `
        <button class="toast-close-btn" aria-label="Close">&times;</button>
        <div class="toast-icon">${iconHtml}</div>
        <div class="toast-content">
            <h4 style="margin: 0; font-size: 0.95rem;">${title}</h4>
            <p style="margin: 0; font-size: 0.85rem; color: var(--text-secondary);">${message}</p>
        </div>
    `;

    toastContainer.appendChild(toast);

    // Add event listener to the close button
    const closeBtn = toast.querySelector('.toast-close-btn');
    closeBtn.addEventListener('click', () => {
        toast.classList.add('fade-out');
        setTimeout(() => toast.remove(), 300); // Wait for fade-out animation
    });
}

// Modal Close Handlers
closeBtns.forEach(btn => {
    btn.addEventListener('click', () => {
        const targetId = btn.getAttribute('data-close');
        if (targetId) {
            document.getElementById(targetId).style.display = 'none';
        }
    });
});

window.onclick = (e) => { 
    if (e.target.classList.contains('modal')) {
        e.target.style.display = "none"; 
    }
};

// Poll Notification Queue
setInterval(async () => {
    try {
        const res = await fetch(`${API_URL}/queue/pop`, { method: 'POST' });
        if (res.status === 200) {
            const log = await res.json();
            if (log) {
                let type = 'info';
                if (log.message.includes('Added') || log.message.includes('Execute')) type = 'success';
                else if (log.message.includes('Deleted')) type = 'danger';
                else if (log.message.includes('Undo') || log.message.includes('Redo')) type = 'warning';
                
                showInfoDialog('System Notification', log.message, type);
            }
        }
    } catch (error) {
        // Handle polling errors silently
    }
}, 1000);
