package com.example.jobconnect.event;

import com.example.jobconnect.model.document.UserLog;

/**
 * An account event that should be written to the user audit log.
 * To audit a new kind of user event, add a record implementing this interface
 * (and its UserLogAction); AuditService handles it without changes.
 */
public interface UserAuditEvent {

    String username();

    String ipAddress();

    UserLog.UserLogAction action();

    /** Database id of the user, if the event knows it. */
    default Long userId() {
        return null;
    }

    /** Email of the user, if the event knows it. */
    default String email() {
        return null;
    }
}
