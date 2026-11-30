console.log("login.js loaded");

document.addEventListener("DOMContentLoaded", function () {

    const form = document.getElementById("loginForm");
    const errorBox = document.getElementById("loginError");

    if (!form) {
        console.error("loginForm not found");
        return;
    }

    console.log("Login form found");

    form.onsubmit = async function (e) {

        e.preventDefault();
        console.log("Login submit triggered");

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        if (errorBox) {
            errorBox.style.display = "none";
            errorBox.textContent = "";
        }

        if (!email || !password) {
            showError("Please enter email and password");
            return;
        }

        try {

            const response = await fetch("/api/users/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    email: email,
                    password: password
                })
            });

            const data = await response.json().catch(() => ({}));

            console.log("Response:", response.status, data);

            if (!response.ok) {
                throw new Error(data.message || "Invalid email or password");
            }

            localStorage.setItem("jwtToken", data.token);
            localStorage.setItem("userEmail", data.email || email);
            localStorage.setItem("userFullName", data.fullName || "");

            console.log("Login successful");

            window.location.href = "/dashboard";

        } catch (err) {

            console.error("Login failed:", err);
            showError(err.message || "Login failed");

        }

    };

    function showError(message) {
        if (!errorBox) return;
        errorBox.textContent = message;
        errorBox.style.display = "block";
    }

});