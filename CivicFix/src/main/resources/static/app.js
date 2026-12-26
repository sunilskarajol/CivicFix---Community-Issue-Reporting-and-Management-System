const API = "/api/complaints";
const form = document.getElementById("complaintForm");
const formMessage = document.getElementById("formMessage");
const reportsList = document.getElementById("reportsList");
const statusFilter = document.getElementById("statusFilter");

async function loadComplaints() {
  try {
    const response = await fetch(API);
    if (!response.ok) throw new Error("Could not load reports.");
    const complaints = await response.json();
    updateStats(complaints);
    renderComplaints(complaints);
  } catch (error) {
    reportsList.innerHTML = '<p class="empty">Could not connect to the server. Make sure Spring Boot and MySQL are running.</p>';
  }
}

function updateStats(items) {
  document.getElementById("totalCount").textContent = items.length;
  document.getElementById("pendingCount").textContent = items.filter(x => x.status === "PENDING").length;
  document.getElementById("progressCount").textContent = items.filter(x => x.status === "IN_PROGRESS").length;
  document.getElementById("resolvedCount").textContent = items.filter(x => x.status === "RESOLVED").length;
}

function safe(value) {
  return String(value ?? "").replace(/[&<>"']/g, ch => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  }[ch]));
}

function renderComplaints(items) {
  const selected = statusFilter.value;
  const visible = selected === "ALL" ? items : items.filter(x => x.status === selected);
  if (!visible.length) {
    reportsList.innerHTML = '<p class="empty">No reports to show yet. Be the first to report a local issue.</p>';
    return;
  }
  reportsList.innerHTML = visible.map(c => `
    <article class="report-card">
      <div class="report-card-top">
        <div><div class="category">${safe(c.category)} · #${c.id}</div><h3>${safe(c.title)}</h3></div>
        <span class="status ${safe(c.status)}">${safe(c.status.replace("_", " "))}</span>
      </div>
      <p class="report-description">${safe(c.description)}</p>
      <div class="report-meta"><span>⌖ ${safe(c.location)}</span><span>Severity: ${safe(c.severity)}</span><span>Affected: ${safe(c.affectedPeople)}</span></div>
      <div class="priority">Priority score: ${safe(c.priorityScore)}/100</div>
      <div class="admin-controls">
        <select id="status-${c.id}" aria-label="Change status for complaint ${c.id}">
          <option value="PENDING" ${c.status === "PENDING" ? "selected" : ""}>Pending</option>
          <option value="IN_PROGRESS" ${c.status === "IN_PROGRESS" ? "selected" : ""}>In progress</option>
          <option value="RESOLVED" ${c.status === "RESOLVED" ? "selected" : ""}>Resolved</option>
        </select>
        <button onclick="updateStatus(${c.id})">Update status</button>
      </div>
    </article>`).join("");
}

form.addEventListener("submit", async event => {
  event.preventDefault();
  formMessage.className = "message";
  formMessage.textContent = "Submitting report…";
  const data = Object.fromEntries(new FormData(form).entries());
  data.affectedPeople = Number(data.affectedPeople);
  try {
    const response = await fetch(API, {
      method: "POST",
      headers: {"Content-Type": "application/json"},
      body: JSON.stringify(data)
    });
    const result = await response.json();
    if (!response.ok) throw new Error(result.error || "Please check the form and try again.");
    formMessage.className = "message success";
    formMessage.textContent = result.message + " Complaint ID: " + result.complaint.id;
    form.reset();
    form.elements.affectedPeople.value = 1;
    await loadComplaints();
    document.getElementById("reports").scrollIntoView({behavior: "smooth"});
  } catch (error) {
    formMessage.className = "message error";
    formMessage.textContent = error.message || "Could not submit the report.";
  }
});

async function updateStatus(id) {
  const status = document.getElementById(`status-${id}`).value;
  try {
    const response = await fetch(`${API}/${id}/status`, {
      method: "PATCH",
      headers: {"Content-Type": "application/json"},
      body: JSON.stringify({status})
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(result.error || "Status update failed.");
    await loadComplaints();
  } catch (error) {
    alert(error.message);
  }
}

statusFilter.addEventListener("change", loadComplaints);
loadComplaints();
