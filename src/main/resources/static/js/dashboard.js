document.addEventListener("DOMContentLoaded", () => {
    initializeDashboard();

    // Attach Sign Now button click event
    const signBtn = document.getElementById("signNowBtn");

    if (signBtn) {
        signBtn.addEventListener("click", openPdfSign);
    } else {
        console.error("signNowBtn not found");
    }
});

// ===============================
// JWT token helper
// ===============================
function getToken() {
    return localStorage.getItem("jwtToken");
}

// ===============================
// Initialize dashboard
// ===============================
async function initializeDashboard() {
    const token = getToken();

    if (!token) {
        window.location.href = "/login";
        return;
    }

    await loadDashboard();
    setupUploadForm();
}

// ===============================
// Safe DOM update helper
// ===============================
function setText(id, value) {
    const el = document.getElementById(id);
    if (el) {
        el.textContent = value ?? "-";
    }
}

// ===============================
// Load dashboard data
// ===============================
async function loadDashboard() {
    try {
        const response = await fetch("/api/dashboard", {
            headers: {
                "Authorization": "Bearer " + getToken()
            }
        });

        if (response.status === 401) {
            throw new Error("Unauthorized");
        }

        if (!response.ok) {
            throw new Error(await response.text());
        }

        const dashboard = await response.json();

        // Statistics
        setText("totalDocuments", dashboard.totalDocuments || 0);
        setText("verifiedDocuments", dashboard.verifiedDocuments || 0);
        setText("pendingDocuments", dashboard.pendingDocuments || 0);

        // Signature version
        setText(
            "signatureVersion",
            dashboard.signatureVersion || "Not Registered"
        );

        setText(
            "signatureVersionBottom",
            dashboard.signatureVersion || "Not Registered"
        );

        // Profile summary
        setText("profileName", dashboard.fullName || "User");
        setText("profileEmail", dashboard.email || "-");
        setText("profilePhone", dashboard.phone || "-");
        setText("memberSince", dashboard.memberSince || "-");

        // Sidebar
        setText("sidebarUserName", dashboard.fullName || "User");
        setText("sidebarUserEmail", dashboard.email || "-");

        const sidebarAvatar = document.getElementById("sidebarAvatar");
        if (sidebarAvatar) {
            sidebarAvatar.textContent = (dashboard.fullName || "U")
                .charAt(0)
                .toUpperCase();
        }

        // Header
        setText("topUserName", dashboard.fullName || "User");

        const topAvatar = document.getElementById("topUserAvatar");
        if (topAvatar) {
            topAvatar.textContent = (dashboard.fullName || "U")
                .charAt(0)
                .toUpperCase();
        }

        // Signature previews
        updateSignatureImage(
            "signatureImage",
            "noSignatureText",
            dashboard.signatureImagePath
        );

        updateSignatureImage(
            "signatureImageBottom",
            "noSignatureTextBottom",
            dashboard.signatureImagePath
        );

        // Recent documents
        renderRecentDocuments(dashboard.recentDocuments);

    } catch (error) {

        console.error("Dashboard error:", error);

        if (error.message === "Unauthorized") {
            localStorage.removeItem("jwtToken");
            window.location.href = "/login";
        }
    }
}

// ===============================
// Update signature image
// ===============================
function updateSignatureImage(imageId, textId, imagePath) {

    const image = document.getElementById(imageId);
    const text = document.getElementById(textId);

    if (!image || !text) return;

    if (imagePath && imagePath.trim() !== "") {

        // Force browser to reload latest image
        image.src = imagePath + "?t=" + new Date().getTime();

        image.style.display = "block";
        text.style.display = "none";

        image.onerror = function () {
            image.style.display = "none";
            text.style.display = "block";
        };

    } else {

        image.style.display = "none";
        text.style.display = "block";
    }
}

// ===============================
// Render recent documents
// ===============================
function renderRecentDocuments(documents) {

    const tbody = document.getElementById("recentDocumentsBody");
    if (!tbody) return;

    tbody.innerHTML = "";

    if (!documents || documents.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="4"
                    style="text-align:center;color:#64748b;">
                    No documents uploaded yet
                </td>
            </tr>
        `;
        return;
    }

    documents.forEach(doc => {

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${doc.documentName}</td>
            <td>${doc.documentType}</td>
            <td>${doc.status}</td>
            <td>${formatDate(doc.uploadedOn)}</td>
        `;

        tbody.appendChild(row);
    });
}

// ===============================
// Upload modal
// ===============================
function openUploadModal() {

    const modal = document.getElementById("uploadModal");
    if (modal) modal.style.display = "flex";
}

function closeUploadModal() {

    const modal = document.getElementById("uploadModal");
    if (modal) modal.style.display = "none";

    const form = document.getElementById("uploadForm");
    if (form) form.reset();
}

window.addEventListener("click", event => {

    const modal = document.getElementById("uploadModal");

    if (modal && event.target === modal) {
        closeUploadModal();
    }
});

// ===============================
// Upload document
// ===============================
function setupUploadForm() {

    const uploadForm = document.getElementById("uploadForm");

    if (!uploadForm) return;

    uploadForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const formData = new FormData(uploadForm);

        try {

            const response = await fetch(
                "/api/documents/upload",
                {
                    method: "POST",
                    headers: {
                        "Authorization":
                            "Bearer " + getToken()
                    },
                    body: formData
                });

            if (response.ok) {

                alert("Document uploaded successfully");

                closeUploadModal();

                await loadDashboard();

            } else {

                alert(await response.text());
            }

        } catch (error) {

            console.error(error);

            alert("Upload failed");
        }
    });
}

// ===============================
// Logout
// ===============================
function logout() {

    localStorage.removeItem("jwtToken");
    localStorage.removeItem("userEmail");
    localStorage.removeItem("userFullName");

    window.location.href = "/login";
}

// ===============================
// Date formatting
// ===============================
function formatDate(dateString) {

    if (!dateString) return "-";

    return new Date(dateString).toLocaleDateString(
        "en-IN",
        {
            day: "2-digit",
            month: "short",
            year: "numeric"
        });
}
// ===============================
// Open PDF signing page
// ===============================
function openPdfSign() {
    console.log("Opening PDF Sign page...");

    const token = localStorage.getItem("jwtToken");

    if (!token) {
        window.location.href = "/login";
        return;
    }

    // Redirect to PDF signing page
    window.location.href = "/pdf-sign";
}