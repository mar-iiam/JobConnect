package com.example.jobconnect.repository.mongo;

import com.example.jobconnect.model.document.AppLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AppLogRepository extends MongoRepository<AppLog, String> {
}
