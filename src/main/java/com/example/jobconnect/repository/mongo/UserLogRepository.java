package com.example.jobconnect.repository.mongo;

import com.example.jobconnect.model.document.UserLog;
import org.springframework.data.repository.Repository;

/**
 * Append-only audit log: only the operations callers need are exposed.
 * Extends the marker Repository (not MongoRepository) on purpose, so audit
 * entries cannot be updated or deleted through this interface.
 */
public interface UserLogRepository extends Repository<UserLog, String> {

    UserLog save(UserLog log);
}
