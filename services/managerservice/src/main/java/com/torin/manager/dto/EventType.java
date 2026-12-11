package com.torin.manager.dto;

public enum EventType {
    STOP_HANDLER,
    STOP_SESSION,
    START_SESSION,
    SESSION_CANCELLING,
    SESSION_SUCCESS,
    SESSION_FAILED,
    SESSION_CANCELED,
    SESSION_REQUEST,
    SESSION_QR_CODE,
    RESPONSE_SESSION,

    START_HANDLER,
    HANDLER_STARTED,
    HANDLER_STOPPED,
    HANDLER_STOPPING,
    HANDLER_STARTING,
    HANDLER_FAILED,
    HANDLER_LOST,

    HANDLER_MULTIPLE_RUNNING,
    HANDLER_MULTIPLE_STOPPED,

    WRITER_METRIC,
    WRITER_OFFLINE,
    WRITER_ONLINE,

    WORKER_ONLINE,
    WORKER_OFFLINE,
                    
    
    NOTIFICATION;

    public static EventType from(String type) {
        if (type == null) {
            throw new IllegalStateException("Type not must is null");
        }
        try {
            return EventType.valueOf(type);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e);
        }
    }
}
