document.addEventListener("DOMContentLoaded", function () {

    // =========================================================
    // ELEMENTS
    // =========================================================

    const pdfFile = document.getElementById("pdfFile");
    const fileName = document.getElementById("fileName");
    const verifyBtn = document.getElementById("verifyBtn");

    const loading = document.getElementById("loading");

    const resultCard = document.getElementById("resultCard");
    const resultTitle = document.getElementById("resultTitle");
    const resultMessage = document.getElementById("resultMessage");
    const statusBadge = document.getElementById("statusBadge");


    // =========================================================
    // FILE SELECTION
    // =========================================================

    pdfFile.addEventListener("change", function () {

        if (!pdfFile.files || pdfFile.files.length === 0) {

            fileName.textContent = "No file selected";

            resultCard.style.display = "none";

            return;
        }

        const file = pdfFile.files[0];

        // Check PDF
        if (
            file.type !== "application/pdf" &&
            !file.name.toLowerCase().endsWith(".pdf")
        ) {

            alert("Please select a PDF file.");

            pdfFile.value = "";

            fileName.textContent = "No file selected";

            resultCard.style.display = "none";

            return;
        }

        // Show selected filename
        fileName.textContent = file.name;

        // Hide previous verification result
        resultCard.style.display = "none";
    });


    // =========================================================
    // VERIFY BUTTON
    // =========================================================

    verifyBtn.addEventListener("click", async function () {

        // -----------------------------------------------------
        // CHECK FILE
        // -----------------------------------------------------

        if (!pdfFile.files || pdfFile.files.length === 0) {

            alert("Please select a signed PDF first.");

            return;
        }


        const file = pdfFile.files[0];


        // -----------------------------------------------------
        // CHECK PDF
        // -----------------------------------------------------

        if (
            file.type !== "application/pdf" &&
            !file.name.toLowerCase().endsWith(".pdf")
        ) {

            alert("Only PDF files are allowed.");

            return;
        }


        // -----------------------------------------------------
        // GET JWT TOKEN
        // -----------------------------------------------------

        const token = localStorage.getItem("jwtToken");

        console.log(
            "JWT token exists:",
            !!token
        );


        if (!token) {

            showInvalidResult(
                "Login session expired. Please login again."
            );

            return;
        }


        // -----------------------------------------------------
        // CREATE FORM DATA
        // -----------------------------------------------------

        const formData = new FormData();

        formData.append(
            "pdfFile",
            file
        );


        // -----------------------------------------------------
        // SHOW LOADING
        // -----------------------------------------------------

        loading.style.display = "flex";

        resultCard.style.display = "none";

        verifyBtn.disabled = true;

        verifyBtn.textContent = "🛡️ Verifying...";


        try {

            // =================================================
            // SEND PDF TO BACKEND
            // =================================================

            const response = await fetch(
                "/api/verify/document",
                {
                    method: "POST",

                    headers: {
                        "Authorization": "Bearer " + token
                    },

                    body: formData,

                    credentials: "same-origin"
                }
            );


            console.log(
                "Verification response:",
                response.status
            );


            // =================================================
            // READ RESPONSE
            // =================================================

            let result = null;

            try {

                result = await response.json();

            } catch (jsonError) {

                console.error(
                    "Response is not JSON:",
                    jsonError
                );

            }


            // =================================================
            // SUCCESS
            // =================================================

            if (response.ok) {

                console.log(
                    "Verification result:",
                    result
                );


                if (
                    result &&
                    result.status &&
                    result.status.toUpperCase() === "VALID"
                ) {

                    showValidResult(result);

                } else {

                    showInvalidResult(
                        result && result.message
                            ? result.message
                            : "Document verification failed."
                    );
                }

                return;
            }


            // =================================================
            // 401
            // =================================================

            if (response.status === 401) {

                showInvalidResult(
                    "Your login session has expired. Please login again."
                );

                return;
            }


            // =================================================
            // 403
            // =================================================

            if (response.status === 403) {

                console.error(
                    "403 Forbidden:",
                    result
                );

                showInvalidResult(
                    result && result.message
                        ? result.message
                        : "You are not authorized to verify this document."
                );

                return;
            }


            // =================================================
            // OTHER SERVER ERROR
            // =================================================

            showInvalidResult(
                result && result.message
                    ? result.message
                    : "Document verification failed."
            );

        } catch (error) {

            console.error(
                "Verification error:",
                error
            );

            showInvalidResult(
                "Unable to connect to the verification server."
            );

        } finally {

            loading.style.display = "none";

            verifyBtn.disabled = false;

            verifyBtn.textContent =
                "🛡️ Verify Document";
        }

    });


    // =========================================================
    // SHOW VALID
    // =========================================================

    function showValidResult(result) {

        resultCard.style.display = "block";


        resultTitle.textContent =
            "Valid Document";


        resultMessage.textContent =
            result && result.message
                ? result.message
                : "BioSign signature verified successfully. The document is authentic and contains valid BioSign signature metadata.";


        statusBadge.textContent =
            "✓ VALID";


        statusBadge.className =
            "status-badge valid";


        resultCard.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });
    }


    // =========================================================
    // SHOW INVALID
    // =========================================================

    function showInvalidResult(message) {

        resultCard.style.display = "block";


        resultTitle.textContent =
            "Invalid Document";


        resultMessage.textContent =
            message ||
            "This document could not be verified.";


        statusBadge.textContent =
            "✕ INVALID";


        statusBadge.className =
            "status-badge invalid";


        resultCard.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });
    }

});