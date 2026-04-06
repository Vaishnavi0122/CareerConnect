const page = document.body.dataset.page;

function destinationForUser(user) {
  return user.role === "EMPLOYER" ? "/jobs.html" : "/applications.html";
}

async function fetchJson(url, options = {}) {
  const response = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    credentials: "same-origin",
    ...options
  });

  if (!response.ok) {
    let message = "Request failed";
    try {
      const data = await response.json();
      message = data.message || data.error || message;
    } catch (error) {
      message = await response.text() || message;
    }
    throw new Error(message);
  }

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  if (!text) {
    return null;
  }

  return JSON.parse(text);
}

function showMessage(element, text, isError = false) {
  if (!element) return;
  element.textContent = text;
  element.classList.remove("hidden");
  element.style.background = isError ? "rgba(180, 35, 24, 0.1)" : "rgba(15, 108, 91, 0.08)";
  element.style.borderColor = isError ? "rgba(180, 35, 24, 0.22)" : "rgba(15, 108, 91, 0.18)";
}

function attachPasswordToggles() {
  document.querySelectorAll(".eye-button").forEach(button => {
    button.addEventListener("click", () => {
      const field = button.parentElement.querySelector(`input[name="${button.dataset.target}"]`);
      if (field) {
        field.type = field.type === "password" ? "text" : "password";
      }
    });
  });
}

async function getCurrentUser() {
  try {
    return await fetchJson("/api/auth/me");
  } catch (error) {
    return null;
  }
}

async function redirectIfAuthenticated() {
  const user = await getCurrentUser();
  if (user) {
    window.location.href = destinationForUser(user);
    return true;
  }
  return false;
}

async function requireAuth() {
  const user = await getCurrentUser();
  if (!user) {
    window.location.href = "/login.html";
    return null;
  }
  return user;
}

function wireLogout() {
  const logoutButton = document.getElementById("logout-button");
  if (!logoutButton) return;
  logoutButton.addEventListener("click", async () => {
    await fetchJson("/api/auth/logout", { method: "POST" });
    window.location.href = "/login.html";
  });
}

function rolePayload(form, role) {
  const payload = Object.fromEntries(new FormData(form).entries());
  payload.role = role;
  return payload;
}

function formatMoney(value) {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 0
  }).format(value || 0);
}

function formatDateTime(value) {
  if (!value) return "Not scheduled";
  return new Date(value).toLocaleString("en-IN", {
    dateStyle: "medium",
    timeStyle: "short"
  });
}

function renderStats(summary, role) {
  const statsEl = document.getElementById("stats");
  if (!statsEl) return;

  const items = role === "EMPLOYER"
    ? [
        ["Your Jobs", summary.totalJobs],
        ["Active Jobs", summary.activeJobs],
        ["Applicants", summary.totalApplications],
        ["Scheduled", summary.interviewsScheduled],
        ["Completed", summary.interviewsCompleted],
        ["Offers Sent", summary.offersSent]
      ]
    : [
        ["Open Jobs", summary.totalJobs],
        ["Active Jobs", summary.activeJobs],
        ["My Applications", summary.totalApplications],
        ["Scheduled", summary.interviewsScheduled],
        ["Completed", summary.interviewsCompleted],
        ["Offers", summary.offersSent]
      ];

  statsEl.innerHTML = items.map(([label, value]) => `
    <article class="stat-card">
      <span>${label}</span>
      <strong>${value}</strong>
    </article>
  `).join("");
}

function renderCurrentUser(user) {
  const nameEl = document.getElementById("current-user-name");
  const metaEl = document.getElementById("current-user-meta");
  if (nameEl) nameEl.textContent = user.fullName;
  if (metaEl) {
    const roleLabel = user.role === "EMPLOYER" ? `Employer${user.companyName ? ` at ${user.companyName}` : ""}` : "Applicant";
    metaEl.textContent = `${user.email} | ${roleLabel}`;
  }
}

function renderJobs(jobs) {
  const jobsEl = document.getElementById("jobs");
  if (!jobsEl) return;

  jobsEl.innerHTML = jobs.length ? jobs.map(job => `
    <article class="job-item">
      <h3>${job.title}</h3>
      <p><strong>${job.company}</strong> in ${job.location}</p>
      <div class="pill-row">
        <span class="pill">${job.jobType.replaceAll("_", " ")}</span>
        <span class="pill">${job.experienceLevel}</span>
        <span class="pill">${formatMoney(job.salary)}</span>
        <span class="pill">${job.active ? "Active" : "Closed"}</span>
      </div>
      <p>${job.description}</p>
    </article>
  `).join("") : `<p class="empty">No jobs available for this view yet.</p>`;
}

function renderJobOptions(jobs) {
  const jobSelect = document.getElementById("job-select");
  if (!jobSelect) return;
  const activeJobs = jobs.filter(job => job.active);
  jobSelect.innerHTML = activeJobs.length
    ? activeJobs.map(job => `<option value="${job.id}">${job.title} - ${job.company}</option>`).join("")
    : `<option value="">No active jobs available</option>`;
}

function renderApplications(applications, user, reload) {
  const applicationsEl = document.getElementById("applications");
  if (!applicationsEl) return;
  const isEmployer = user.role === "EMPLOYER";

  applicationsEl.innerHTML = applications.length ? applications.map(application => `
    <article class="application-item">
      <h3>${application.applicantName}</h3>
      <p><strong>${application.jobTitle}</strong> at ${application.company}</p>
      <p>${application.email} | ${application.phone}</p>
      <p>${application.coverLetter || "No cover letter submitted."}</p>
      <a href="${application.resumeLink}" target="_blank" rel="noreferrer">Open resume</a>
      ${isEmployer ? `
      <div class="workflow-panel">
        <label class="field-label">Application Status</label>
        <select class="status-select" data-id="${application.id}">
          ${["APPLIED", "UNDER_REVIEW", "INTERVIEW_SCHEDULED", "INTERVIEW_COMPLETED", "OFFER_SENT", "REJECTED", "HIRED"].map(status => `
            <option value="${status}" ${status === application.status ? "selected" : ""}>${status.replaceAll("_", " ")}</option>
          `).join("")}
        </select>
        <label class="field-label">Interview Time</label>
        <input class="workflow-input" data-field="interviewScheduledAt" data-id="${application.id}" type="datetime-local" value="${application.interviewScheduledAt ? application.interviewScheduledAt.slice(0, 16) : ""}">
        <label class="field-label">Interview Location / Mode</label>
        <input class="workflow-input" data-field="interviewMode" data-id="${application.id}" type="text" value="${application.interviewMode || ""}" placeholder="Google Meet link or office address">
        <label class="field-label">Interview Letter</label>
        <textarea class="workflow-input" data-field="interviewLetter" data-id="${application.id}" placeholder="Interview instructions">${application.interviewLetter || ""}</textarea>
        <label class="field-label">Offer Letter</label>
        <textarea class="workflow-input" data-field="offerLetter" data-id="${application.id}" placeholder="Offer letter text">${application.offerLetter || ""}</textarea>
        <label class="field-label">Rejection Letter</label>
        <textarea class="workflow-input" data-field="rejectionLetter" data-id="${application.id}" placeholder="Rejection note">${application.rejectionLetter || ""}</textarea>
        <button class="save-workflow-button" type="button" data-id="${application.id}">Save Candidate Update</button>
      </div>` : `
      <div class="candidate-updates">
        <div class="pill-row">
          <span class="pill">${application.status.replaceAll("_", " ")}</span>
          ${application.interviewScheduledAt ? `<span class="pill">Interview: ${formatDateTime(application.interviewScheduledAt)}</span>` : ""}
        </div>
        ${application.interviewMode ? `<p><strong>Interview Mode:</strong> ${application.interviewMode}</p>` : ""}
        ${application.interviewLetter ? `<div class="letter-box"><strong>Interview Letter</strong><p>${application.interviewLetter}</p></div>` : ""}
        ${application.offerLetter ? `<div class="letter-box success-box"><strong>Offer Letter</strong><p>${application.offerLetter}</p></div>` : ""}
        ${application.rejectionLetter ? `<div class="letter-box danger-box"><strong>Update Letter</strong><p>${application.rejectionLetter}</p></div>` : ""}
      </div>`}
    </article>
  `).join("") : `<p class="empty">No applications found for this account yet.</p>`;

  if (isEmployer) {
    document.querySelectorAll(".save-workflow-button").forEach(button => {
      button.addEventListener("click", async event => {
        const id = event.target.dataset.id;
        const status = document.querySelector(`.status-select[data-id="${id}"]`).value;
        const getValue = field => document.querySelector(`.workflow-input[data-field="${field}"][data-id="${id}"]`)?.value || null;

        await fetchJson(`/api/applications/${id}/status`, {
          method: "PUT",
          body: JSON.stringify({
            status,
            interviewScheduledAt: getValue("interviewScheduledAt") || null,
            interviewMode: getValue("interviewMode"),
            interviewLetter: getValue("interviewLetter"),
            offerLetter: getValue("offerLetter"),
            rejectionLetter: getValue("rejectionLetter")
          })
        });

        await reload();
      });
    });
  }
}

async function initLoginPage() {
  if (await redirectIfAuthenticated()) return;

  const pairs = [
    { formId: "applicant-login-form", messageId: "applicant-login-message", role: "APPLICANT", endpoint: "/api/auth/login" },
    { formId: "employer-login-form", messageId: "employer-login-message", role: "EMPLOYER", endpoint: "/api/auth/login" },
    { formId: "applicant-google-form", messageId: "applicant-login-message", role: "APPLICANT", endpoint: "/api/auth/google" },
    { formId: "employer-google-form", messageId: "employer-login-message", role: "EMPLOYER", endpoint: "/api/auth/google" }
  ];

  pairs.forEach(({ formId, messageId, role, endpoint }) => {
    const form = document.getElementById(formId);
    const messageEl = document.getElementById(messageId);
    if (!form || !messageEl) {
      return;
    }
    form.addEventListener("submit", async event => {
      event.preventDefault();
      try {
        const payload = rolePayload(form, role);
        const user = await fetchJson(endpoint, {
          method: "POST",
          body: JSON.stringify(payload)
        });
        window.location.href = destinationForUser(user);
      } catch (error) {
        showMessage(messageEl, error.message, true);
      }
    });
  });
}

async function initSignupPage() {
  if (await redirectIfAuthenticated()) return;

  const pairs = [
    { formId: "applicant-signup-form", messageId: "applicant-signup-message", role: "APPLICANT" },
    { formId: "employer-signup-form", messageId: "employer-signup-message", role: "EMPLOYER" }
  ];

  pairs.forEach(({ formId, messageId, role }) => {
    const form = document.getElementById(formId);
    const messageEl = document.getElementById(messageId);
    if (!form || !messageEl) {
      return;
    }
    form.addEventListener("submit", async event => {
      event.preventDefault();
      try {
        const payload = rolePayload(form, role);
        const user = await fetchJson("/api/auth/signup", {
          method: "POST",
          body: JSON.stringify(payload)
        });
        window.location.href = destinationForUser(user);
      } catch (error) {
        showMessage(messageEl, error.message, true);
      }
    });
  });
}

async function initForgotPasswordPage() {
  if (await redirectIfAuthenticated()) return;

  const forgotForm = document.getElementById("forgot-form");
  const resetForm = document.getElementById("reset-form");
  const forgotMessage = document.getElementById("forgot-message");
  const resetMessage = document.getElementById("reset-message");

  if (!forgotForm || !resetForm || !forgotMessage || !resetMessage) {
    return;
  }

  forgotForm.addEventListener("submit", async event => {
    event.preventDefault();
    try {
      const payload = Object.fromEntries(new FormData(forgotForm).entries());
      const response = await fetchJson("/api/auth/forgot-password", {
        method: "POST",
        body: JSON.stringify(payload)
      });
      showMessage(forgotMessage, `${response.message} Reset code: ${response.resetToken}`);
      resetForm.elements.email.value = payload.email;
      resetForm.elements.resetToken.value = response.resetToken;
    } catch (error) {
      showMessage(forgotMessage, error.message, true);
    }
  });

  resetForm.addEventListener("submit", async event => {
    event.preventDefault();
    try {
      const payload = Object.fromEntries(new FormData(resetForm).entries());
      await fetchJson("/api/auth/reset-password", {
        method: "POST",
        body: JSON.stringify(payload)
      });
      showMessage(resetMessage, "Password updated. You can now log in.");
    } catch (error) {
      showMessage(resetMessage, error.message, true);
    }
  });
}

async function loadJobsPage(user, search = "") {
  const [summary, jobs] = await Promise.all([
    fetchJson("/api/dashboard/summary"),
    fetchJson(search ? `/api/jobs?search=${encodeURIComponent(search)}` : "/api/jobs")
  ]);

  renderCurrentUser(user);
  renderStats(summary, user.role);
  renderJobs(jobs);

  const employerPanel = document.getElementById("employer-job-panel");
  const applicantPanel = document.getElementById("applicant-job-panel");
  const title = document.getElementById("jobs-page-title");
  const subtitle = document.getElementById("jobs-page-subtitle");
  const kicker = document.getElementById("jobs-role-kicker");
  const listTitle = document.getElementById("jobs-list-title");

  if (user.role === "EMPLOYER") {
    employerPanel.classList.remove("hidden");
    applicantPanel.classList.add("hidden");
    title.textContent = "Employer Job Console";
    subtitle.textContent = "Post and manage only your organization's job listings.";
    kicker.textContent = "Employer Workspace";
    listTitle.textContent = "Your Job Posts";
  } else {
    employerPanel.classList.add("hidden");
    applicantPanel.classList.remove("hidden");
    title.textContent = "Explore Opportunities";
    subtitle.textContent = "Browse currently active roles from employer accounts.";
    kicker.textContent = "Applicant Workspace";
    listTitle.textContent = "Available Jobs";
  }
}

async function initJobsPage() {
  const user = await requireAuth();
  if (!user) return;

  wireLogout();
  const searchInput = document.getElementById("job-search");
  const jobForm = document.getElementById("job-form");

  if (!searchInput) {
    return;
  }

  if (jobForm) {
    jobForm.addEventListener("submit", async event => {
      event.preventDefault();
      const formData = new FormData(jobForm);
      const payload = Object.fromEntries(formData.entries());
      payload.salary = Number(payload.salary);
      payload.active = formData.get("active") === "on";

      await fetchJson("/api/jobs", {
        method: "POST",
        body: JSON.stringify(payload)
      });

      jobForm.reset();
      jobForm.elements.active.checked = true;
      await loadJobsPage(user, searchInput.value);
    });
  }

  searchInput.addEventListener("input", async event => {
    await loadJobsPage(user, event.target.value);
  });

  await loadJobsPage(user);
}

async function loadApplicationsPage(user) {
  const requests = [
    fetchJson("/api/dashboard/summary"),
    fetchJson("/api/applications")
  ];

  if (user.role === "APPLICANT") {
    requests.splice(1, 0, fetchJson("/api/jobs"));
  }

  const results = await Promise.all(requests);
  const summary = results[0];
  const jobs = user.role === "APPLICANT" ? results[1] : [];
  const applications = user.role === "APPLICANT" ? results[2] : results[1];

  renderCurrentUser(user);
  renderStats(summary, user.role);
  renderApplications(applications, user, () => loadApplicationsPage(user));

  const applicantPanel = document.getElementById("applicant-application-panel");
  const employerPanel = document.getElementById("employer-application-panel");
  const title = document.getElementById("applications-page-title");
  const subtitle = document.getElementById("applications-page-subtitle");
  const kicker = document.getElementById("applications-role-kicker");
  const listTitle = document.getElementById("applications-list-title");

  if (user.role === "EMPLOYER") {
    applicantPanel.classList.add("hidden");
    employerPanel.classList.remove("hidden");
    title.textContent = "Application Pipeline";
    subtitle.textContent = "Review resumes, schedule interviews, and send offer or rejection letters to candidates.";
    kicker.textContent = "Employer Workspace";
    listTitle.textContent = "Applications for Your Jobs";
  } else {
    applicantPanel.classList.remove("hidden");
    employerPanel.classList.add("hidden");
    title.textContent = "My Applications";
    subtitle.textContent = "Track your application progress, interview schedule, and decision letters.";
    kicker.textContent = "Applicant Workspace";
    listTitle.textContent = "My Submitted Applications";
    renderJobOptions(jobs);
  }
}

async function initApplicationsPage() {
  const user = await requireAuth();
  if (!user) return;

  wireLogout();
  const applicationForm = document.getElementById("application-form");

  if (applicationForm) {
    applicationForm.addEventListener("submit", async event => {
      event.preventDefault();
      const payload = Object.fromEntries(new FormData(applicationForm).entries());
      payload.jobId = Number(payload.jobId);

      await fetchJson("/api/applications", {
        method: "POST",
        body: JSON.stringify(payload)
      });

      applicationForm.reset();
      await loadApplicationsPage(user);
    });
  }

  await loadApplicationsPage(user);
}

attachPasswordToggles();

if (page === "login") {
  initLoginPage();
} else if (page === "signup") {
  initSignupPage();
} else if (page === "forgot-password") {
  initForgotPasswordPage();
} else if (page === "jobs") {
  initJobsPage();
} else if (page === "applications") {
  initApplicationsPage();
}
