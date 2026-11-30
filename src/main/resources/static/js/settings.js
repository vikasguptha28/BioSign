document.addEventListener("DOMContentLoaded", function () {

    const notificationToggle =
        document.getElementById("notificationToggle");

    const statusMessage =
        document.getElementById("statusMessage");

    const logoutButton =
        document.getElementById("logoutButton");

    const logoutBtn =
        document.getElementById("logoutBtn");


    // -----------------------------------
    // Load notification preference
    // -----------------------------------

    const savedNotificationSetting =
        localStorage.getItem("biosign_notifications");

    if (savedNotificationSetting !== null) {

        notificationToggle.checked =
            savedNotificationSetting === "true";
    }


    // -----------------------------------
    // Save notification preference
    // -----------------------------------

    notificationToggle.addEventListener("change", function () {

        localStorage.setItem(
            "biosign_notifications",
            notificationToggle.checked
        );

        showMessage("Notification preference updated.");
    });


    // -----------------------------------
    // Logout
    // -----------------------------------

    function logout() {

        localStorage.removeItem("token");
        localStorage.removeItem("jwtToken");

        window.location.href = "/";
    }


    if (logoutButton) {
        logoutButton.addEventListener("click", logout);
    }


    if (logoutBtn) {
        logoutBtn.addEventListener("click", function (event) {

            event.preventDefault();

            logout();
        });
    }


    // -----------------------------------
    // Success message
    // -----------------------------------

    function showMessage(message) {

        statusMessage.textContent = message;

        statusMessage.style.display = "block";

        setTimeout(function () {

            statusMessage.style.display = "none";

        }, 2500);
    }

});