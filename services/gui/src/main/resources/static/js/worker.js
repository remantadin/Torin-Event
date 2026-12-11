const activeWorker = document.getElementById('activeWorkers');

function addWorker() {
    let val = parseInt(activeWorker.textContent, 10);
    val += 1;
    activeWorker.textContent = val;
}

function removeWorker() {
    let val = parseInt(activeWorker.textContent, 10);
    if (val > 0) {
        val -= 1;
        activeWorker.textContent = val;
    }
}