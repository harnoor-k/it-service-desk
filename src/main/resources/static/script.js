const API_URL = "/api/tickets";

let allTickets = [];

const PRIORITY_CLASSES = {
    Critical: "priority-critical",
    High: "priority-high",
    Medium: "priority-medium",
    Low: "priority-low"
};

const STATUS_CLASSES = {
    Open: "status-open",
    "In Progress": "status-in-progress",
    Resolved: "status-resolved",
    Closed: "status-closed"
};

const getElement = id => document.getElementById(id);

// =====================================
// LOAD TICKETS
// =====================================

async function loadTickets() {
    const tableBody = getElement("ticketTableBody");

    tableBody.innerHTML = `
        <tr>
            <td colspan="7" class="loading">Loading tickets...</td>
        </tr>
    `;

    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Could not retrieve tickets.");
        }

        allTickets = await response.json();

        updateStatistics();
        filterTickets();

    } catch (error) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="7" class="loading">
                    Unable to load tickets. Check your server connection.
                </td>
            </tr>
        `;

        getElement("ticketCount").textContent = "Could not load tickets";
        console.error("API error:", error);
    }
}

// =====================================
// UPDATE DASHBOARD STATISTICS
// =====================================

function updateStatistics() {
    const total = allTickets.length;
    const open = allTickets.filter(ticket => ticket.status === "Open").length;
    const inProgress = allTickets.filter(
        ticket => ticket.status === "In Progress"
    ).length;
    const resolved = allTickets.filter(
        ticket => ticket.status === "Resolved" || ticket.status === "Closed"
    ).length;

    getElement("totalTickets").textContent = total;
    getElement("openTickets").textContent = open;
    getElement("inProgressTickets").textContent = inProgress;
    getElement("resolvedTickets").textContent = resolved;
}

// =====================================
// SAFE TEXT OUTPUT
// =====================================

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

// =====================================
// DISPLAY TICKETS
// =====================================

function displayTickets(tickets) {
    const tableBody = getElement("ticketTableBody");

    if (tickets.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="7" class="loading">No tickets found.</td>
            </tr>
        `;

        getElement("ticketCount").textContent =
            `Showing 0 of ${allTickets.length} tickets`;
        return;
    }

    tableBody.innerHTML = tickets.map(ticket => {
        const priorityClass = PRIORITY_CLASSES[ticket.priority] || "";
        const statusClass = STATUS_CLASSES[ticket.status] || "";

        return `
            <tr>
                <td class="ticket-id">#${escapeHTML(ticket.id)}</td>
                <td class="ticket-title">${escapeHTML(ticket.title)}</td>
                <td>${escapeHTML(ticket.category)}</td>
                <td>
                    <span class="badge ${priorityClass}">
                        ${escapeHTML(ticket.priority)}
                    </span>
                </td>
                <td>
                    <span class="badge ${statusClass}">
                        ${escapeHTML(ticket.status)}
                    </span>
                </td>
                <td>${escapeHTML(ticket.assignedTechnician || "Unassigned")}</td>
                <td>
                    <div class="action-buttons">
                        <button
                            type="button"
                            class="edit-btn"
                            data-action="edit"
                            data-id="${escapeHTML(ticket.id)}"
                            aria-label="Edit ticket ${escapeHTML(ticket.id)}">
                            Edit
                        </button>
                        <button
                            type="button"
                            class="delete-btn"
                            data-action="delete"
                            data-id="${escapeHTML(ticket.id)}"
                            aria-label="Delete ticket ${escapeHTML(ticket.id)}">
                            Delete
                        </button>
                    </div>
                </td>
            </tr>
        `;
    }).join("");

    getElement("ticketCount").textContent =
        `Showing ${tickets.length} of ${allTickets.length} tickets`;
}

// =====================================
// SEARCH AND FILTER TICKETS
// =====================================

function filterTickets() {
    const searchValue = getElement("searchInput").value.trim().toLowerCase();
    const statusValue = getElement("statusFilter").value;
    const priorityValue = getElement("priorityFilter").value;

    const filteredTickets = allTickets.filter(ticket => {
        const matchesSearch =
            String(ticket.id).includes(searchValue)
            || String(ticket.title ?? "").toLowerCase().includes(searchValue);

        const matchesStatus =
            statusValue === "all" || ticket.status === statusValue;

        const matchesPriority =
            priorityValue === "all" || ticket.priority === priorityValue;

        return matchesSearch && matchesStatus && matchesPriority;
    });

    displayTickets(filteredTickets);
}

// =====================================
// CREATE TICKET MODAL
// =====================================

const ticketModal = getElement("ticketModal");
const ticketForm = getElement("ticketForm");

function openTicketModal() {
    ticketModal.classList.add("active");
    getElement("ticketTitle").focus();
}

function closeTicketModal() {
    ticketModal.classList.remove("active");
    ticketForm.reset();
    getElement("submitTicket").disabled = false;
    getElement("submitTicket").textContent = "Create Ticket";
}

getElement("openCreateModal").addEventListener("click", openTicketModal);
getElement("closeCreateModal").addEventListener("click", closeTicketModal);
getElement("cancelCreateTicket").addEventListener("click", closeTicketModal);

ticketModal.addEventListener("click", event => {
    if (event.target === ticketModal) {
        closeTicketModal();
    }
});

// =====================================
// CREATE TICKET
// =====================================

ticketForm.addEventListener("submit", async event => {
    event.preventDefault();

    const submitButton = getElement("submitTicket");

    const newTicket = {
        title: getElement("ticketTitle").value.trim(),
        description: getElement("ticketDescription").value.trim(),
        category: getElement("ticketCategory").value,
        priority: getElement("ticketPriority").value,
        assignedTechnician: getElement("assignedTechnician").value.trim()
    };

    try {
        submitButton.disabled = true;
        submitButton.textContent = "Creating...";

        const response = await fetch(API_URL, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(newTicket)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Could not create ticket.");
        }

        closeTicketModal();
        await loadTickets();
        alert(`Ticket #${result.id} created successfully!`);

    } catch (error) {
        alert(error.message);
        console.error("Ticket creation error:", error);

    } finally {
        submitButton.disabled = false;
        submitButton.textContent = "Create Ticket";
    }
});

// =====================================
// EDIT TICKET MODAL
// =====================================

const editTicketModal = getElement("editTicketModal");
const editTicketForm = getElement("editTicketForm");

function openEditModal(ticketId) {
    const ticket = allTickets.find(item => item.id === ticketId);

    if (!ticket) {
        alert("Ticket not found. Refresh the dashboard and try again.");
        return;
    }

    getElement("editTicketId").value = ticket.id;
    getElement("editTicketSubtitle").textContent =
        `Editing ticket #${ticket.id}: ${ticket.title}`;
    getElement("editTicketStatus").value = ticket.status;
    getElement("editTicketPriority").value = ticket.priority;
    getElement("editAssignedTechnician").value =
        ticket.assignedTechnician || "";

    editTicketModal.classList.add("active");
    getElement("editTicketStatus").focus();
}

function closeEditModal() {
    editTicketModal.classList.remove("active");
    editTicketForm.reset();
    getElement("saveTicketChanges").disabled = false;
    getElement("saveTicketChanges").textContent = "Save Changes";
}

getElement("closeEditModal").addEventListener("click", closeEditModal);
getElement("cancelEditTicket").addEventListener("click", closeEditModal);

editTicketModal.addEventListener("click", event => {
    if (event.target === editTicketModal) {
        closeEditModal();
    }
});

// =====================================
// SAVE TICKET CHANGES
// =====================================

editTicketForm.addEventListener("submit", async event => {
    event.preventDefault();

    const ticketId = getElement("editTicketId").value;
    const saveButton = getElement("saveTicketChanges");

    const updatedTicket = {
        status: getElement("editTicketStatus").value,
        priority: getElement("editTicketPriority").value,
        assignedTechnician:
            getElement("editAssignedTechnician").value.trim()
    };

    try {
        saveButton.disabled = true;
        saveButton.textContent = "Saving...";

        const response = await fetch(`${API_URL}/${ticketId}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(updatedTicket)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Could not update ticket.");
        }

        closeEditModal();
        await loadTickets();
        alert(`Ticket #${ticketId} updated successfully!`);

    } catch (error) {
        alert(error.message);
        console.error("Ticket update error:", error);

    } finally {
        saveButton.disabled = false;
        saveButton.textContent = "Save Changes";
    }
});

// =====================================
// DELETE TICKET
// =====================================

async function deleteTicket(ticketId) {
    const ticket = allTickets.find(item => item.id === ticketId);

    if (!ticket) {
        alert("Ticket not found. Refresh the dashboard and try again.");
        return;
    }

    const confirmed = confirm(
        `Are you sure you want to delete ticket #${ticketId}?\n\n`
        + `${ticket.title}\n\n`
        + "This action cannot be undone."
    );

    if (!confirmed) {
        return;
    }

    try {
        const response = await fetch(`${API_URL}/${ticketId}`, {
            method: "DELETE"
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Could not delete ticket.");
        }

        await loadTickets();
        alert(`Ticket #${ticketId} deleted successfully!`);

    } catch (error) {
        alert(error.message);
        console.error("Ticket deletion error:", error);
    }
}

// =====================================
// TABLE AND NAVIGATION ACTIONS
// =====================================

getElement("ticketTableBody").addEventListener("click", event => {
    const button = event.target.closest("button[data-action]");

    if (!button) {
        return;
    }

    const ticketId = Number(button.dataset.id);

    if (button.dataset.action === "edit") {
        openEditModal(ticketId);
    } else if (button.dataset.action === "delete") {
        deleteTicket(ticketId);
    }
});

document.querySelectorAll("[data-status-filter]").forEach(link => {
    link.addEventListener("click", () => {
        getElement("statusFilter").value = link.dataset.statusFilter;
        filterTickets();
    });
});

// =====================================
// EVENT LISTENERS
// =====================================

getElement("searchInput").addEventListener("input", filterTickets);
getElement("statusFilter").addEventListener("change", filterTickets);
getElement("priorityFilter").addEventListener("change", filterTickets);
getElement("refreshButton").addEventListener("click", loadTickets);
getElement("refreshTableButton").addEventListener("click", loadTickets);

document.addEventListener("keydown", event => {
    if (event.key === "Escape") {
        closeTicketModal();
        closeEditModal();
    }
});

// =====================================
// INITIALIZE DASHBOARD
// =====================================

loadTickets();
