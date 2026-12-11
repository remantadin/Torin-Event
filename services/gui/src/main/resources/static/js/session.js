const modalSes = new bootstrap.Modal(document.getElementById('SessionModal'));
const form = document.getElementById('SessionForm');
const inputContainer = document.getElementById('inputContainer');
const inputLabel = document.getElementById('input_label');
const inputField = document.getElementById('input_value');
const sendInputBtn = document.getElementById('sendInput');
const button_start = document.getElementById('button_start');
const spinner = document.getElementById('spinner');
const qrContainer = document.getElementById("logInfoQRCode");
const enableForQRCode = document.getElementById("enableForQRCode");
const phoneContainer = document.getElementById('phoneNumber');
const apiIdContainer = document.getElementById('apiId');
const hashContainer = document.getElementById('hash');

async function openSessionModal() {
    form.reset();
    try {
        const url = `/api/v1/sessions/active-stage`;
        const response = await fetch(url);
        if (response.status === 200) {
            const operation = await response.json();
            console.log(operation);
            phoneContainer.value = operation.sessionConfig.phone;
            apiIdContainer.value = operation.sessionConfig.apiId;
            hashContainer.value = operation.sessionConfig.hash;
            enableForQRCode.checked = operation.sessionConfig.withQR;
            phoneContainer.disabled = true;
            apiIdContainer.disabled = true;
            hashContainer.disabled = true;
            button_start.disabled = true;
            updateModalIntoStage(operation.stage, operation.message);
        }

    } catch (err) {
        alert('Error: ' + err.message);
    }
    modalSes.show();
}

function clearWorkPlace() {
    inputContainer.style.display = 'none';
    inputField.value = '';
    button_start.disabled = false;
    spinner.style.display = 'none';
    enableForQRCode.disabled = false;
    enableForQRCode.checked = false;
    qrContainer.innerHTML = '';
}

async function sessionStop() {
    try {
        await fetch('/api/v1/sessions/stop', { method: 'POST' });
    }
    catch (err) {
        alert("Network error: " + err);
    }
}

form.onsubmit = async function (e) {
    e.preventDefault();

    const formData = new FormData(form);
    formData.set("withQR", enableForQRCode.checked);
    try {
        button_start.disabled = true;
        enableForQRCode.disabled = true;
        spinner.style.display = 'block';
        const response = await fetch('/api/v1/sessions/start', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) {
            const errText = await response.text();
            clearWorkPlace();
            alert("Error: " + errText);
        } else {
            const resultText = await response.text();
            alert("OperationId: " + resultText);
        }
    } catch (err) {
        clearWorkPlace();
        alert("Network error: " + err);
    }
};


function updateModalIntoStage(stage, message) {

    switch (stage) {
        case "VERIFICATION_CODE":
            console.log(stage);
            inputField.value = '';
            qrContainer.innerHTML = '';
            sendInputBtn.disabled = false;
            enableForQRCode.disabled = true;
            spinner.style.display = 'none';
            inputContainer.style.display = 'block';
            inputLabel.textContent = "Enter the code from Telegram";
            inputLabel.dataset.stage = "VERIFICATION_CODE";
            break;
        case "PASSWORD":
            console.log(stage);
            inputField.value = '';
            qrContainer.innerHTML = '';
            sendInputBtn.disabled = false;
            enableForQRCode.disabled = true;
            spinner.style.display = 'none';
            inputContainer.style.display = 'block';
            inputLabel.textContent = "Enter your password (2FA)";
            inputLabel.dataset.stage = "PASSWORD";
            break;
        case "QR_CODE":
            inputField.value = '';
            enableForQRCode.checked = true;
            enableForQRCode.disabled = true;
            inputContainer.style.display = 'none';
            spinner.style.display = 'block';
            qrContainer.innerHTML = `
                <p>Scan the QR code using Telegram</p>
                <img src="${message}" alt="QR Code" />
                `;
            qrContainer.style.display = "block";
            break;
        case "CANCELED":
        case "SUCCESS":
        case "FAILED":
            phoneContainer.disabled = false;
            apiIdContainer.disabled = false;
            hashContainer.disabled = false;
            button_start.disabled = false;
            qrContainer.innerHTML = '';
            sendInputBtn.disabled = true;
            enableForQRCode.disabled = false;
            spinner.style.display = 'none';
            inputContainer.style.display = 'none';
            break;
        default:
            break;
    }
}

function handleSessionRequest(data) {
    updateModalIntoStage(data.data.stage, null);
}

function handleSessionQRCode(data) {
    updateModalIntoStage("QR_CODE", data.data.message);
}

function handleSessionCanceled(data) {
    updateModalIntoStage("CANCELED", null);
    alert("Canceled: " + JSON.stringify(data.data));
}

function handleSessionSuccess(data) {
    updateModalIntoStage("SUCCESS", null);
    alert("Success: " + JSON.stringify(data.data));
}

function handleSessionFailed(data) {
    updateModalIntoStage("FAILED", null);
    alert("Failed: " + JSON.stringify(data.data));
}

sendInputBtn.addEventListener('click', async () => {
    const value = inputField.value;
    spinner.style.display = 'block';
    if (!inputLabel.dataset.stage || !value) return;

    try {
        const formData = new FormData();
        formData.append("type", inputLabel.dataset.stage);
        formData.append("value", value);
        sendInputBtn.disabled = true;

        const response = await fetch('/api/v1/sessions/response', {
            method: 'POST',
            body: formData
        });
        if (!response.ok) {
            const err = await response.text();
            alert("Input error: " + err);
        }
    } catch (err) {
        alert("Network error: " + err);
    }
});
