package com.anu.encrypttool.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.anu.encrypttool.model.OperationLog;

public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    List<OperationLog> findByUserId(Long userId);
    List<OperationLog> findAllByOrderByTimestampDesc();
    List<OperationLog> findByUserIdOrderByTimestampDesc(Long userId);
    List<OperationLog> findByOperationTypeOrderByTimestampDesc(String operationType);
    long countByUserIdAndOperationType(Long userId, String operationType);

}

