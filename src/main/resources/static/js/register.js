document.addEventListener("DOMContentLoaded", () => {

    const registerForm = document.getElementById("registerForm");

    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const fullName = document.getElementById("fullName").value.trim();
        const email = document.getElementById("email").value.trim();
        const phone = document.getElementById("phone").value.trim();
        const governmentIdNumber = document.getElementById("governmentIdNumber").value.trim();
        const password = document.getElementById("password").value;

        const user = {
            fullName: fullName,
            email: email,
            phone: phone,
            governmentIdNumber: governmentIdNumber,
            password: password
        };

        try {
            const response = await fetch("/api/users/register", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(user)
            });

            let message = "Registration failed.";

            const contentType = response.headers.get("content-type");

            if (contentType && contentType.includes("application/json")) {
                const data = await response.json();
                message = data.message || JSON.stringify(data);
            } else {
                message = await response.text();
            }

            if (response.ok) {
                alert("Registration successful! Please login.");
                window.location.href = "/login";
            } else {
                alert(message);
            }

        } catch (error) {
            console.error("Registration error:", error);
            alert("Unable to connect to the server.");
        }
    });

});