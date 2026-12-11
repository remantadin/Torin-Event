
let currentSubmitHandler = null;

window.addEventListener('DOMContentLoaded', () => {
    const hash = window.location.hash;
    if (hash) {
        const el = document.querySelector(hash);
        if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
});

function deleteHandler(id) {
    if (confirm("Are you sure you want to delete the handler??")) {
        fetch(`api/v1/handlers/${id}`, { method: 'DELETE' })
            .then(r => {
                if (r.ok) location.reload();
            });
    }
}

async function editHandler(id) {
    const response = await fetch(`api/v1/handlers/${id}`, { method: 'GET' });
    const handler = await response.json();
    openHandlerModal(handler);
}

async function openHandlerModal(handler = null) {

    const modalEl = document.getElementById('HandlerModal');
    const modal = new bootstrap.Modal(modalEl);
    const form = document.getElementById('HandlerForm');

    const select_session = document.getElementById('select_session');
    select_session.innerHTML = '<option value="">-- Select --</option>';
    try {
        const url = `/api/v1/sessions/free-sessions`;
        const response = await fetch(url);
        if (!response.ok) throw new Error(`Network error: ${response.status}`);

        const sessions = await response.json();
        if (!Array.isArray(sessions)) {
            alert('Incorrect data: ' + JSON.stringify(sessions));
            return;
        }

        sessions.forEach(session => {
            const option = document.createElement('option');
            option.value = session.phone;
            option.text = `${session.phone} | ${session.updatedAt}`;
            select_session.appendChild(option);
        });
    } catch (err) {
        alert('Error: ' + err.message);
    }

    form.reset();
    if (currentSubmitHandler) {
        form.removeEventListener('submit', currentSubmitHandler);
        currentSubmitHandler = null;
    }

    if (handler) {
        const option = document.createElement('option');
        option.value = handler.phone;
        option.text = handler.phone;
        select_session.appendChild(option);
        select_session.value = handler.phone;
        currentSubmitHandler = async function (e) {
            e.preventDefault();
            const formData = new FormData(form);
            const data = Object.fromEntries(formData.entries());
            try {
                const response = await fetch(`api/v1/handlers/${handler.id}`, {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(data)
                });

                if (response.ok) {
                    const result = await response.json();
                    alert('The data has been successfully updated!');
                    modal.hide();
                    window.location.href = `#handler_${result.id}`;
                    location.reload();
                } else {
                    const error = await response.json();
                    alert(`Error: ${error.message || 'Unknow error'}`);
                }
            } catch (error) {
                alert('Network error: ' + error.message);
            }
        };

        document.getElementById('HandlerLabel').textContent = 'Edit handler';

        document.getElementById('id_handler').value = handler.id;
        document.getElementById('select_category').value = handler.category;
        document.getElementById('Name').value = handler.nameHandler;
        document.getElementById('api_id').value = handler.apiId;
        document.getElementById('hash').value = handler.hash;
        select_session.value = handler.phone;
        select_session.text = handler.phone;
        const mediaCheckbox = document.getElementById("enableDirInputMedia");
        const mediaInput = document.getElementById("DirectoryForMedia");
        const mediaBlock = document.getElementById("dirInputBlockMedia");
        mediaCheckbox.checked = false;
        mediaBlock.style.display = "none";
        mediaInput.value = "";
        mediaInput.required = false;

        if (handler.directoryForMedia) {
            mediaCheckbox.checked = true;
            mediaBlock.style.display = "block";
            mediaInput.value = handler.directoryForMedia;
            mediaInput.required = true;
        }

        const photoCheckbox = document.getElementById("enableDirInputPhoto");
        const photoInput = document.getElementById("DirectoryForPhoto");
        const photoBlock = document.getElementById("dirInputBlockPhoto");
        photoCheckbox.checked = false;
        photoBlock.style.display = "none"
        photoInput.value = "";
        photoInput.required = false;

        if (handler.directoryForUserPhoto) {
            photoCheckbox.checked = true;
            photoBlock.style.display = "block";
            photoInput.value = handler.directoryForUserPhoto;
            photoInput.required = true;
        }

    }
    else {

        currentSubmitHandler = async function (e) {
            e.preventDefault();
            const formData = new FormData(form);
            const data = Object.fromEntries(formData);
            try {
                const response = await fetch(`api/v1/handlers`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(data)
                });

                if (response.ok) {
                    const result = await response.json();
                    alert('Handler create!');
                    modal.hide();
                    window.location.href = `#handler_${result.id}`;
                    location.reload();
                } else {
                    const error = await response.json();
                    alert(`Error: ${error.message || 'Unknow error'}`);
                }
            } catch (error) {
                alert('Network error: ' + error.message);
            }
        };

        document.getElementById("dirInputBlockMedia").style.display = "none";
        document.getElementById("dirInputBlockPhoto").style.display = "none";
        document.getElementById('HandlerLabel').textContent = 'New handler';
    }
    if (currentSubmitHandler) {
        form.addEventListener('submit', currentSubmitHandler);
    }
    modal.show();
}

const modalTog = document.getElementById("HandlerModal");
if (modalTog) {

    modalTog.querySelectorAll(".toggle-input").forEach(function (checkbox) {
        checkbox.addEventListener("change", function () {
            const targetSelector = this.dataset.target;
            const requiredSelector = this.dataset.required;
            const block = modalTog.querySelector(targetSelector);
            const input = modalTog.querySelector(requiredSelector);

            if (this.checked) {
                if (block) block.style.display = "block";
                if (input) input.setAttribute("required", "required");
            } else {
                if (block) block.style.display = "none";
                if (input) {
                    input.removeAttribute("required");
                    input.value = "";
                }
            }
        });
    });
}

document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.handler-status').forEach(span => {
        const handlerId = span.dataset.handlerId;
        const status = span.textContent.trim();

        updateHandlerStatus(handlerId, status);
    });
});

function getStatusClass(status) {
    switch (status) {
        case 'RUNNING':
            return 'status-running';

        case 'STOPPED':
            return 'status-stopped';

        case 'STARTING':
            return 'status-starting';

        case 'STOPPING':
            return 'status-stopping';

        case 'FAILED':
            return 'status-error';

        case 'LOST':
            return 'status-lost';

        default:
            return 'status-stopped';
    }
}

async function startHandler(id) {
    const startBut = document.getElementById(`start_${id}`);
    if (startBut.disabled === true) return;
    startBut.disabled = true;
    document.getElementById(`setting_${id}`).disabled = true;
    document.getElementById(`delete_${id}`).disabled = true;
    document.getElementById(`spinner_${id}`).style.display = "block";

    try {
        const response = await fetch(`/api/v1/handlers/${id}/start`, { method: 'POST' });

        if (response.ok) {
            updateHandlerStatus(id, "STARTING");
        } else {
            const result = await response.json();
            updateHandlerStatus(id, "FAILED", result?.message);
        }
    } catch (err) {
        updateHandlerStatus(id, "FAILED", err.message);
    }
}

async function stopHandler(id) {
    const stopBut = document.getElementById(`stop_${id}`);
    if (stopBut.disabled === true) return;
    stopBut.disabled = true;
    document.getElementById(`spinner_${id}`).style.display = "block";
    try {
        const response = await fetch(`/api/v1/handlers/${id}/stop`, { method: 'POST' });
        if (response.ok) {
            updateHandlerStatus(id, "STOPPING");
        }
        else {
            const result = await response.json();
            updateHandlerStatus(id, "FAILED", result.message);
        }
    }
    catch (err) {
        updateHandlerStatus(id, "FAILED", err.message);
    }

}

function updateHandlerWorker(handlerId, workerId) {
    const workerBlock = document.getElementById(`worker_block_${handlerId}`);
    const workerValue = document.getElementById(`worker_${handlerId}`);

    if (!workerBlock || !workerValue) {
        return;
    }

    const hasWorker =
        workerId !== null &&
        workerId !== undefined &&
        String(workerId).trim() !== '';

    if (hasWorker) {
        workerValue.textContent = workerId;
        workerBlock.style.display = 'inline-flex';
    } else {
        workerValue.textContent = '';
        workerBlock.style.display = 'none';
    }
}

function updateHandlerStatus(handlerId, newStatus, newError) {
    const spinner = document.getElementById(`spinner_${handlerId}`);
    const span = document.getElementById(`status_${handlerId}`);

    const startBtn = document.getElementById(`start_${handlerId}`);
    const stopBtn = document.getElementById(`stop_${handlerId}`);
    const settingsBtn = document.getElementById(`setting_${handlerId}`);
    const deleteBtn = document.getElementById(`delete_${handlerId}`);

    if (!span) return;

    // Update status badge
    span.classList.remove(
        'status-running',
        'status-stopped',
        'status-starting',
        'status-stopping',
        'status-error',
        'status-lost'
    );

    span.classList.add(...getStatusClass(newStatus).split(' '));
    span.textContent = newStatus;

    // Update error block
    const errorContainer = document.getElementById(
        `error_container_${handlerId}`
    );
    const errorMessage = document.getElementById(
        `error_stat_${handlerId}`
    );

    if (errorContainer && errorMessage) {
        const hasError = newError !== null
            && newError !== undefined
            && String(newError).trim() !== '';

        errorContainer.style.display = hasError ? 'block' : 'none';
        errorMessage.textContent = hasError ? newError : '';
    }

    // Update controls
    switch (newStatus) {
        case 'STARTING':
            if (stopBtn) stopBtn.disabled = true;
            if (startBtn) startBtn.disabled = true;
            if (settingsBtn) settingsBtn.disabled = true;
            if (deleteBtn) deleteBtn.disabled = true;
            break;

        case 'STOPPING':
            if (startBtn) startBtn.disabled = true;
            if (stopBtn) stopBtn.disabled = true;
            if (settingsBtn) settingsBtn.disabled = true;
            if (deleteBtn) deleteBtn.disabled = true;
            break;

        case 'RUNNING':
            if (spinner) spinner.style.display = 'none';

            if (stopBtn) stopBtn.disabled = false;
            if (startBtn) startBtn.disabled = true;
            if (settingsBtn) settingsBtn.disabled = true;
            if (deleteBtn) deleteBtn.disabled = true;

            updateRunningHadlersCount('RUNNING');
            break;

        case 'LOST':
            if (spinner) spinner.style.display = 'none';

            if (stopBtn) stopBtn.disabled = true;
            if (startBtn) startBtn.disabled = true;
            if (settingsBtn) settingsBtn.disabled = true;
            if (deleteBtn) deleteBtn.disabled = true;

            updateRunningHadlersCount('LOST');
            break;

        case 'FAILED':
        case 'STOPPED':
        default:
            if (spinner) spinner.style.display = 'none';

            if (stopBtn) stopBtn.disabled = true;
            if (startBtn) startBtn.disabled = false;
            if (settingsBtn) settingsBtn.disabled = false;
            if (deleteBtn) deleteBtn.disabled = false;

            updateRunningHadlersCount('FAILED');
            break;
    }
}

function updateRunningHadlersCount(mode) {
    const val = document.getElementById("runningHandlers");
    if (val) {
        let parts = val.textContent.split("/");
        let left = parseInt(parts[0], 10);
        let right = parseInt(parts[1], 10);
        if (mode === "RUNNING") {
            if (left < right) {
                left += 1;
            }
        }
        else {
            if (left > 0) {
                left -= 1;
            }
        }
        val.textContent = `${left}/${right}`;
    }
}

function updateStatusMultipleHandler(handlerIds, status, workerId) {
    handlerIds.forEach(element => {
        updateHandlerStatus(element, status, null);
        updateHandlerWorker(element, workerId);
    });
}

async function runAll() {
    const handlers = document.querySelectorAll("[data-handler-id]");

    for (const handler of handlers) {
        const id = handler.dataset.handlerId;

        await startHandler(id);
    }
}

async function stopAll() {
    const handlers = document.querySelectorAll("[data-handler-id]");

    for (const handler of handlers) {
        const id = handler.dataset.handlerId;

        await stopHandler(id);
    }
}

