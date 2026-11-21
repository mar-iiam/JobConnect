package com.example.jobconnect.repository.mongo;

import com.example.jobconnect.model.document.UserLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserLogRepository extends MongoRepository<UserLog, String> {
}