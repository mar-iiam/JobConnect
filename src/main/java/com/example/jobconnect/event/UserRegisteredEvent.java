package com.example.jobconnect.event;

import com.example.jobconnect.model.document.UserLog;

public record UserRegisteredEvent(Long userId, String username, String email, String ipAddress)
        implements UserAuditEvent {

    @Override
    public UserLog.UserLogAction action() {
        return UserLog.UserLogAction.REGISTRATION;
    }
}
