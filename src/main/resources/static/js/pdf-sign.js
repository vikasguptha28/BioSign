let pdfDocument = null;
let currentPage = 1;
let scale = 1.5;

let selectedX = 0;
let selectedY = 0;

const canvas = document.getElementById("pdfCanvas");
const context = canvas.getContext("2d");
const signButton = document.getElementById("signHereBtn");
const pdfContainer = document.getElementById("pdfContainer");
const downloadBtn = document.getElementById("downloadSignedPdf");

document.getElementById("uploadBtn").addEventListener("click", loadPdf);

// ===============================
// Load PDF
// ===============================
async function loadPdf() {
    const file = document.getElementById("pdfFile").files[0];

    if (!file) {
        alert("Please select a PDF file");
        return;
    }

    const arrayBuffer = await file.arrayBuffer();

    pdfDocument = await pdfjsLib.getDocument({
        data: arrayBuffer
    }).promise;

    currentPage = 1;
    await renderPage(currentPage);

    signButton.style.display = "none";
    downloadBtn.style.display = "none";
}

// ===============================
// Render page
// ===============================
async function renderPage(pageNumber) {

    const page = await pdfDocument.getPage(pageNumber);

    const viewport = page.getViewport({ scale });

    canvas.width = viewport.width;
    canvas.height = viewport.height;

    context.clearRect(0, 0, canvas.width, canvas.height);

    await page.render({
        canvasContext: context,
        viewport
    }).promise;
}

// ===============================
// Click position
// ===============================
canvas.addEventListener("click", function (event) {

    if (!pdfDocument) return;

    const rect = canvas.getBoundingClientRect();

    const displayX = event.clientX - rect.left;
    const displayY = event.clientY - rect.top;

    const scaleX = canvas.width / rect.width;
    const scaleY = canvas.height / rect.height;

    const canvasX = displayX * scaleX;
    const canvasY = displayY * scaleY;

    // PDF coordinates
    selectedX = canvasX / scale;
    selectedY = canvasY / scale;

    console.log({
        page: currentPage,
        x: selectedX,
        y: selectedY
    });

    const canvasRect = canvas.getBoundingClientRect();
    const containerRect = pdfContainer.getBoundingClientRect();

    const buttonX = canvasRect.left - containerRect.left + displayX;
    const buttonY = canvasRect.top - containerRect.top + displayY;

    signButton.style.left = buttonX + "px";
    signButton.style.top = buttonY + "px";
    signButton.style.display = "block";
});

// ===============================
// Quick Sign
// ===============================
signButton.addEventListener("click", quickSign);

async function quickSign() {

    const file = document.getElementById("pdfFile").files[0];

    if (!file) {
        alert("Please load a PDF first");
        return;
    }

    const token = localStorage.getItem("jwtToken");

    const formData = new FormData();

    formData.append("pdf", file);
    formData.append("pageNumber", currentPage);
    formData.append("x", selectedX);
    formData.append("y", selectedY);
    formData.append("width", 120);
    formData.append("height", 30);

    try {

        signButton.disabled = true;
        signButton.textContent = "Signing...";

        const response = await fetch("/api/pdf/sign", {
            method: "POST",
            headers: {
                Authorization: "Bearer " + token
            },
            body: formData
        });

        if (!response.ok) {
            throw new Error(await response.text());
        }

        const blob = await response.blob();
        const arrayBuffer = await blob.arrayBuffer();

        pdfDocument = await pdfjsLib.getDocument({
            data: arrayBuffer
        }).promise;

        currentPage = 1;
        await renderPage(currentPage);

        const url = URL.createObjectURL(blob);

        downloadBtn.href = url;
        downloadBtn.download = "signed_document.pdf";
        downloadBtn.style.display = "inline-flex";

        signButton.style.display = "none";

        alert("Document signed successfully!");

    } catch (e) {

        console.error(e);
        alert(e.message);

    } finally {

        signButton.disabled = false;
        signButton.textContent = "⚡ Quick Sign";
    }
}