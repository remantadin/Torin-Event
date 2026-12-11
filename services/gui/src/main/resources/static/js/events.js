const eventSource = new EventSource('/api/v1/events/management');

eventSource.onopen = function () {
    console.log("SSE CONNECTED");
};

eventSource.onmessage = function (message) {
    console.log(message);
    const data = JSON.parse(message.data);
    
    switch (data.type) {
        case "SESSION_REQUEST":
            handleSessionRequest(data);
            
            break;

        case "SESSION_FAILED":
            handleSessionFailed(data);
            break;
        
        case "SESSION_SUCCESS":
            handleSessionSuccess(data);
            break;
        
        case "SESSION_CANCELED":
            handleSessionCanceled(data);
            break;
        
        case "SESSION_QR_CODE":
            handleSessionQRCode(data);
            break;

        case "HANDLER_STARTED":
            updateHandlerStatus(data.data.handlerId, 'RUNNING', null);
            updateHandlerWorker(data.data.handlerId, data.data.workerId);
            break;
        
        case "HANDLER_STOPPED":
            updateHandlerStatus(data.data.handlerId, 'STOPPED', null);
            updateHandlerWorker(data.data.handlerId, null);
            break;
        
        case "HANDLER_STOPPING":
            updateHandlerStatus(data.data.handlerId, 'STOPPING', null);
            break;
        
        case "HANDLER_STARTING":
            updateHandlerStatus(data.data.handlerId, 'STARTING', null);
            break;
        
        case "HANDLER_FAILED":
            updateHandlerStatus(data.data.handlerId, 'FAILED', data.data.message);
            updateHandlerWorker(data.data.handlerId, null);
            break;
        case "HANDLER_LOST":
            updateHandlerStatus(data.data.handlerId, 'LOST', null);
            break;
        case "WORKER_ONLINE":
            addWorker();
            break;
        case "WRITER_ONLINE":
            addWriter(data.data.writerId);
            break;
        case "WRITER_OFFLINE":
            removeWriter(data.data.writerId);
            break;
        case "WRITER_METRIC":
            updateWriterMetric(data.data);
            break;
        case "WORKER_OFFLINE":
            removeWorker();
            updateStatusMultipleHandler(data.data.lostHandlerId, "LOST", null);
            break;
        case "HANDLER_MULTIPLE_RUNNING":
            updateStatusMultipleHandler(data.data.handlerIds, "RUNNING", data.data.workerId);
            break;
        case "HANDLER_MULTIPLE_STOPPED":
            updateStatusMultipleHandler(data.data.handlerIds, "STOPPED", null);
            break;
        case "NOTIFICATION":
            addNotification(data.data.id, data.data.message, data.data.type, data.data.formattedDate);
    }
};

eventSource.onerror = function (error) {
    console.error(
        "SSE error, readyState =",
        eventSource.readyState,
        error
    );
};