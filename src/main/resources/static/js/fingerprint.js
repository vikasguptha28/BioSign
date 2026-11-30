document.addEventListener("DOMContentLoaded", () => {
    loadUserProfile();

    document
        .getElementById("generateBtn")
        .addEventListener("click", registerFingerprint);
});

function getToken() {
    return localStorage.getItem("jwtToken");
}

// ===============================
// Load logged-in user profile
// ===============================
async function loadUserProfile() {
    try {
        const response = await fetch("/api/users/profile", {
            headers: {
                "Authorization": "Bearer " + getToken()
            }
        });

        if (!response.ok) {
            throw new Error(await response.text());
        }

        const user = await response.json();

        document.getElementById("fullName").textContent =
            user.fullName || "-";

        document.getElementById("governmentId").textContent =
            user.governmentIdNumber || "-";

    } catch (error) {
        console.error(error);

        document.getElementById("fullName").textContent =
            "Unable to load";

        document.getElementById("governmentId").textContent =
            "Unable to load";
    }
}

// ===============================
// Register fingerprint
// ===============================
async function registerFingerprint() {

    const button = document.getElementById("generateBtn");

    button.disabled = true;
    button.textContent = "Generating signature styles...";

    try {

        // Create a unique fingerprint template for each user
        const uniqueTemplate =
            "FP_" + Date.now() + "_" + Math.random().toString(36).substring(2);

        const response = await fetch("/api/fingerprint/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + getToken()
            },
            body: JSON.stringify({
                fingerprintTemplate: uniqueTemplate
            })
        });

        const text = await response.text();

        if (response.ok || text.toLowerCase().includes("already")) {

            // After fingerprint registration, load the generated signature styles
            await loadSignatureStyles();
            return;
        }

        throw new Error(text || "Fingerprint registration failed");

    } catch (error) {

        console.error(error);
        alert(error.message);

    } finally {

        button.disabled = false;
        button.textContent = "Generate signature styles";
    }
}
// ===============================
// Load generated signature styles
// ===============================
async function loadSignatureStyles() {

    const container = document.getElementById("stylesContainer");
    container.innerHTML = "<p>Loading signature styles...</p>";

    try {

        const response = await fetch("/api/signature/styles", {
            headers: {
                "Authorization": "Bearer " + getToken()
            }
        });

        if (!response.ok) {
            throw new Error(await response.text());
        }

        const styles = await response.json();

        container.innerHTML = "";

        styles.forEach((style, index) => {

            const card = document.createElement("div");
            card.className = "style-card";

            card.innerHTML = `
                <div class="style-title">Signature style ${index + 1}</div>
                <div class="style-preview">
                    <img src="${style.imagePath}" alt="Signature Style">
                </div>
                <button class="select-btn">Select this style</button>
            `;

            card.querySelector(".select-btn")
                .addEventListener("click", () => {
                    selectSignatureStyle(style);
                });

            container.appendChild(card);
        });

    } catch (error) {
        console.error(error);
        container.innerHTML =
            "<p style='color:red;'>Unable to load signature styles.</p>";
    }
}
// ===============================
// Save selected signature style
// ===============================
async function selectSignatureStyle(style) {

    try {

        const response = await fetch("/api/signature/save", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + getToken()
            },
            body: JSON.stringify({
                signatureStyle: style.styleId,
                previewImagePath: style.imagePath
            })
        });

        const text = await response.text();

        if (!response.ok) {
            throw new Error(text || "Failed to save signature");
        }

        alert("Signature selected successfully!");
        window.location.href = "/dashboard";

    } catch (error) {
        console.error(error);
        alert(error.message);
    }
}