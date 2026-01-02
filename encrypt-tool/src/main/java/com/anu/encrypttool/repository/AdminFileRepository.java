package com.anu.encrypttool.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.anu.encrypttool.model.AdminFile;

public interface AdminFileRepository extends JpaRepository<AdminFile, Long> {
}
