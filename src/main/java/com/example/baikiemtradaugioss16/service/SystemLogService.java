package com.example.baikiemtradaugioss16.service;

import com.example.baikiemtradaugioss16.entity.SystemLog;
import com.example.baikiemtradaugioss16.repository.SystemLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SystemLogService {

    private final SystemLogRepository systemLogRepository;

    public SystemLogService(SystemLogRepository systemLogRepository) {
        this.systemLogRepository = systemLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveSystemLog(String message) {
        SystemLog log = new SystemLog();
        log.setMessage(message);
        systemLogRepository.save(log);
    }
}
