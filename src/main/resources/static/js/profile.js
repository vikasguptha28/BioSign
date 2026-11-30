document.addEventListener("DOMContentLoaded", function () {

    loadProfile();

});


function getToken() {

    return localStorage.getItem("jwtToken");

}


// ======================================
// Load Profile
// ======================================

async function loadProfile() {

    const token = getToken();

    if (!token) {

        window.location.href = "/login";

        return;

    }


    try {

        const response = await fetch(
            "/api/users/profile",
            {
                method: "GET",

                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );


        if (response.status === 401) {

            logout();

            return;

        }


        if (!response.ok) {

            throw new Error(
                "Unable to load profile"
            );

        }


        const profile = await response.json();


        // Full Name

        setText(
            "fullName",
            profile.fullName || "-"
        );

        setText(
            "profileFullName",
            profile.fullName || "-"
        );


        // Email

        setText(
            "profileEmail",
            profile.email || "-"
        );


        // Phone

        setText(
            "profilePhone",
            profile.phone || "-"
        );


        // Government ID

        setText(
            "governmentId",
            profile.governmentIdNumber || "-"
        );


        // Role

        setText(
            "profileRole",
            profile.role || "-"
        );


        // Status

        const statusElement =
            document.getElementById("profileStatus");

        if (statusElement) {

            statusElement.textContent =
                profile.status || "-";

            if (profile.status === "ACTIVE") {

                statusElement.classList.add(
                    "status-active"
                );

            }

        }


        // Created date

        setText(
            "createdAt",
            formatDate(profile.createdAt)
        );


        // Updated date

        setText(
            "updatedAt",
            formatDate(profile.updatedAt)
        );


        // Avatar

        const firstLetter =
            (profile.fullName || "U")
                .charAt(0)
                .toUpperCase();


        setText(
            "profileAvatar",
            firstLetter
        );

        setText(
            "sidebarAvatar",
            firstLetter
        );

        setText(
            "sidebarUserName",
            profile.fullName || "User"
        );

        setText(
            "sidebarUserEmail",
            profile.email || "-"
        );

        setText(
            "topUserAvatar",
            firstLetter
        );

        setText(
            "topUserName",
            profile.fullName || "User"
        );


    } catch (error) {

        console.error(
            "Profile error:",
            error
        );

    }

}


// ======================================
// Safe text update
// ======================================

function setText(id, value) {

    const element =
        document.getElementById(id);

    if (element) {

        element.textContent = value;

    }

}


// ======================================
// Date formatting
// ======================================

function formatDate(dateString) {

    if (!dateString) {

        return "-";

    }


    const date =
        new Date(dateString);


    return date.toLocaleDateString(
        "en-IN",
        {
            day: "2-digit",
            month: "short",
            year: "numeric"
        }
    );

}


// ======================================
// Logout
// ======================================

function logout() {

    localStorage.removeItem("jwtToken");

    localStorage.removeItem("userEmail");

    localStorage.removeItem("userFullName");

    window.location.href = "/login";

}