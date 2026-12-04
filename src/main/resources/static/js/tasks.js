// ============================================================
// tasks.js — Handles My Tasks dashboard (CRUD, search, filters)
// ============================================================

const welcomeText = document.getElementById("welcomeText");
const logoutBtn = document.getElementById("logoutBtn");
const dashboardMessage = document.getElementById("dashboardMessage");

const totalCount = document.getElementById("totalCount");
const pendingCount = document.getElementById("pendingCount");
const doneCount = document.getElementById("doneCount");

const addTaskForm = document.getElementById("addTaskForm");
const searchInput = document.getElementById("searchInput");
const statusFilter = document.getElementById("statusFilter");
const priorityFilter = document.getElementById("priorityFilter");
const taskListEl = document.getElementById("taskList");

const editModal = document.getElementById("editModal");
const editTaskForm = document.getElementById("editTaskForm");
const closeModalBtn = document.getElementById("closeModalBtn");
const cancelEditBtn = document.getElementById("cancelEditBtn");

let allTasks = [];

// Load current student and tasks when the page opens
document.addEventListener("DOMContentLoaded", initDashboard);

async function initDashboard() {
    try {
        const userRes = await fetch("/api/auth/me");
        if (!userRes.ok) {
            window.location.href = "index.html";
            return;
        }
        const student = await userRes.json();
        welcomeText.textContent = `Hi, ${student.name}`;

        // Set today's date as a helpful default in the Add Task form
        const dueDateInput = document.getElementById("taskDueDate");
        if (!dueDateInput.value) {
            dueDateInput.value = new Date().toISOString().split("T")[0];
        }

        await loadTasks();
    } catch (error) {
        showBanner("Unable to connect to the server.");
    }
}

async function loadTasks() {
    const res = await fetch("/api/tasks");
    if (res.status === 401) {
        window.location.href = "index.html";
        return;
    }
    const data = await res.json();
    if (!res.ok) {
        showBanner(data.error || "Could not load tasks.");
        return;
    }
    allTasks = data;
    updateSummaryCounts();
    renderTasks();
}

// Automatically update Total, Pending, and Done cards
function updateSummaryCounts() {
    const total = allTasks.length;
    const done = allTasks.filter((task) => task.done).length;
    const pending = total - done;

    totalCount.textContent = total;
    pendingCount.textContent = pending;
    doneCount.textContent = done;
}

// Filter tasks by search query, status, and priority, then render cards
function renderTasks() {
    const query = searchInput.value.trim().toLowerCase();
    const status = statusFilter.value;
    const priority = priorityFilter.value;

    const filtered = allTasks.filter((task) => {
        const matchesQuery =
            task.title.toLowerCase().includes(query) ||
            task.subject.toLowerCase().includes(query);

        const matchesStatus =
            status === "All" ||
            (status === "Done" && task.done) ||
            (status === "Pending" && !task.done);

        const matchesPriority =
            priority === "All" || task.priority === priority;

        return matchesQuery && matchesStatus && matchesPriority;
    });

    taskListEl.innerHTML = "";

    if (filtered.length === 0) {
        const empty = document.createElement("div");
        empty.className = "empty-state";
        empty.textContent = allTasks.length === 0
            ? "No tasks yet. Add your first assignment or study goal above!"
            : "No tasks match your current search or filters.";
        taskListEl.appendChild(empty);
        return;
    }

    filtered.forEach((task) => {
        taskListEl.appendChild(createTaskCard(task));
    });
}

function createTaskCard(task) {
    const card = document.createElement("article");
    card.className = `task-card${task.done ? " is-done" : ""}`;

    // Left section: checkbox + title + subject & due date
    const left = document.createElement("div");
    left.className = "task-left";

    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.className = "task-checkbox";
    checkbox.checked = task.done;
    checkbox.setAttribute("aria-label", `Mark ${task.title} as done`);
    checkbox.addEventListener("change", () => toggleTaskDone(task.id, checkbox.checked));

    const info = document.createElement("div");
    info.className = "task-info";

    const titleEl = document.createElement("div");
    titleEl.className = "task-title";
    titleEl.textContent = task.title;

    const metaEl = document.createElement("div");
    metaEl.className = "task-meta";
    metaEl.textContent = `${task.subject} • ${task.taskType} • Due ${formatDate(task.dueDate)}`;

    info.appendChild(titleEl);
    info.appendChild(metaEl);
    left.appendChild(checkbox);
    left.appendChild(info);

    // Right section: priority tag + status tag + edit pencil + orange delete bin
    const right = document.createElement("div");
    right.className = "task-right";

    const priorityTag = document.createElement("span");
    priorityTag.className = `tag priority-${task.priority.toLowerCase()}`;
    priorityTag.textContent = task.priority;
    if (task.priorityLabel) {
        // Shows polymorphic label from StudyTask / PersonalTask on hover
        priorityTag.title = task.priorityLabel;
    }

    const statusTag = document.createElement("span");
    statusTag.className = `tag ${task.done ? "status-done" : "status-pending"}`;
    statusTag.textContent = task.done ? "Done" : "Pending";

    const editBtn = document.createElement("button");
    editBtn.type = "button";
    editBtn.className = "icon-btn";
    editBtn.title = "Edit task";
    editBtn.setAttribute("aria-label", `Edit ${task.title}`);
    editBtn.innerHTML = pencilIconSvg();
    editBtn.addEventListener("click", () => openEditModal(task));

    const deleteBtn = document.createElement("button");
    deleteBtn.type = "button";
    deleteBtn.className = "icon-btn delete-btn";
    deleteBtn.title = "Delete task";
    deleteBtn.setAttribute("aria-label", `Delete ${task.title}`);
    deleteBtn.innerHTML = binIconSvg();
    deleteBtn.addEventListener("click", () => deleteTask(task.id));

    right.appendChild(priorityTag);
    right.appendChild(statusTag);
    right.appendChild(editBtn);
    right.appendChild(deleteBtn);

    card.appendChild(left);
    card.appendChild(right);
    return card;
}

// Add new task
addTaskForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    hideBanner();

    const payload = {
        title: document.getElementById("taskTitle").value.trim(),
        subject: document.getElementById("taskSubject").value.trim(),
        dueDate: document.getElementById("taskDueDate").value,
        priority: document.getElementById("taskPriority").value,
        taskType: document.getElementById("taskType").value
    };

    const res = await fetch("/api/tasks", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    });
    const data = await res.json();

    if (!res.ok) {
        showBanner(data.error || "Could not add task.");
        return;
    }

    addTaskForm.reset();
    document.getElementById("taskDueDate").value = new Date().toISOString().split("T")[0];
    document.getElementById("taskPriority").value = "Medium";
    document.getElementById("taskType").value = "Study";
    await loadTasks();
});

// Mark task done / pending
async function toggleTaskDone(taskId, done) {
    const res = await fetch(`/api/tasks/${taskId}/done`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ done })
    });

    if (!res.ok) {
        showBanner("Could not update task status.");
        await loadTasks();
        return;
    }

    const target = allTasks.find((t) => t.id === taskId);
    if (target) {
        target.done = done;
    }
    updateSummaryCounts();
    renderTasks();
}

// Delete task
async function deleteTask(taskId) {
    const res = await fetch(`/api/tasks/${taskId}`, { method: "DELETE" });
    if (!res.ok) {
        showBanner("Could not delete task.");
        return;
    }
    allTasks = allTasks.filter((t) => t.id !== taskId);
    updateSummaryCounts();
    renderTasks();
}

// Edit modal helpers
function openEditModal(task) {
    document.getElementById("editTaskId").value = task.id;
    document.getElementById("editTaskDone").value = String(task.done);
    document.getElementById("editTitle").value = task.title;
    document.getElementById("editSubject").value = task.subject;
    document.getElementById("editDueDate").value = task.dueDate;
    document.getElementById("editPriority").value = task.priority;
    document.getElementById("editType").value = task.taskType;
    editModal.classList.remove("hidden");
}

function closeEditModal() {
    editModal.classList.add("hidden");
}

closeModalBtn.addEventListener("click", closeEditModal);
cancelEditBtn.addEventListener("click", closeEditModal);
editModal.addEventListener("click", (event) => {
    if (event.target === editModal) {
        closeEditModal();
    }
});

editTaskForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const taskId = document.getElementById("editTaskId").value;

    const payload = {
        title: document.getElementById("editTitle").value.trim(),
        subject: document.getElementById("editSubject").value.trim(),
        dueDate: document.getElementById("editDueDate").value,
        priority: document.getElementById("editPriority").value,
        taskType: document.getElementById("editType").value,
        done: document.getElementById("editTaskDone").value === "true"
    };

    const res = await fetch(`/api/tasks/${taskId}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    });
    const data = await res.json();

    if (!res.ok) {
        showBanner(data.error || "Could not save task changes.");
        return;
    }

    closeEditModal();
    await loadTasks();
});

// Live search & filter listeners
searchInput.addEventListener("input", renderTasks);
statusFilter.addEventListener("change", renderTasks);
priorityFilter.addEventListener("change", renderTasks);

// Logout
logoutBtn.addEventListener("click", async () => {
    await fetch("/api/auth/logout", { method: "POST" });
    window.location.href = "index.html";
});

function formatDate(isoDate) {
    const parts = isoDate.split("-");
    if (parts.length !== 3) {
        return isoDate;
    }
    const date = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
    return date.toLocaleDateString(undefined, { month: "short", day: "numeric", year: "numeric" });
}

function showBanner(message) {
    dashboardMessage.textContent = message;
    dashboardMessage.classList.remove("hidden");
}

function hideBanner() {
    dashboardMessage.textContent = "";
    dashboardMessage.classList.add("hidden");
}

function pencilIconSvg() {
    return `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 20h9"/><path d="M16.5 3.5a2.12 2.12 0 1 1 3 3L7 19l-4 1 1-4Z"/></svg>`;
}

function binIconSvg() {
    return `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/></svg>`;
}
