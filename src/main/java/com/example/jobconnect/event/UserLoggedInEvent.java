package com.example.jobconnect.event;

import com.example.jobconnect.model.document.UserLog;

/** Login only knows the username; userId and email stay null in the log. */
public record UserLoggedInEvent(String username, String ipAddress) implements UserAuditEvent {

    @Override
    public UserLog.UserLogAction action() {
        return UserLog.UserLogAction.LOGIN;
    }
}
