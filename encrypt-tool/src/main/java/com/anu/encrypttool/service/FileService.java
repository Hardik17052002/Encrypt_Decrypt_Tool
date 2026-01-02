package com.anu.encrypttool.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.anu.encrypttool.model.Admin;
import com.anu.encrypttool.model.AdminFile;
import com.anu.encrypttool.model.OperationLog;
import com.anu.encrypttool.repository.AdminFileRepository;
import com.anu.encrypttool.repository.AdminRepository;
import com.anu.encrypttool.repository.OperationLogRepository;

@Service
public class FileService {

    @Autowired
    private AdminFileRepository adminFileRepository;

    @Autowired
    private ExcelService excelService;

    @Autowired
    private OperationLogRepository operationLogRepository;
    
    @Autowired
    private AdminRepository adminRepository;

    @Autowired  
    private EncryptService encryptService;

     // Get file bytes from disk by AdminFile ID  
    public byte[] getFileBytes(Long fileId) throws IOException {
        AdminFile adminFile = adminFileRepository.findById(fileId).orElse(null);
        if (adminFile == null) {
            throw new IllegalArgumentException("File not found with ID: " + fileId);
        }
        
        Path path = Paths.get("admin-files").resolve(adminFile.getFileName());
        return Files.readAllBytes(path);
    }

    
     //Get original filename by AdminFile ID  
    public String getFileName(Long fileId) {
        AdminFile adminFile = adminFileRepository.findById(fileId).orElse(null);
        return adminFile != null ? adminFile.getFileName() : "unknown-file.xlsx";
    }
 
     // Export logs to Excel file and save to database (TYPE SAFE)     
    public void exportLogsToFile(String operationType) throws IOException {
        // 1) Get filtered logs - TYPE SAFE VERSION
        List<OperationLog> logs = getOperationLogs(operationType);
        
        // 2) Generate filename
        String baseName = (operationType == null || operationType.isEmpty())
                ? "all-logs"
                : operationType.toLowerCase() + "-logs";
        String fileName = baseName + "-" + System.currentTimeMillis() + ".xlsx";

        // 3) Convert logs to Excel bytes
        byte[] excelBytes = excelService.logsToExcelBytes(logs);

        // 4) Save to disk
        Path folder = Paths.get("admin-files");
        Files.createDirectories(folder);
        Path path = folder.resolve(fileName);
        Files.write(path, excelBytes);

        // 5) Save metadata to database
        AdminFile adminFile = new AdminFile();
        adminFile.setFileName(fileName);
        adminFile.setCreatedAt(LocalDateTime.now());
        adminFileRepository.save(adminFile);
    }

    // TYPE SAFE - Returns List<OperationLog> directly (NO List<?>)
    private List<OperationLog> getOperationLogs(String operationType) {
        if (operationType == null || operationType.isEmpty()) {
            return operationLogRepository.findAllByOrderByTimestampDesc();
        }
        return operationLogRepository.findByOperationTypeOrderByTimestampDesc(operationType);
    }

    // 1. For admin login
    public Admin findAdminById(Long adminId) {
        return adminRepository.findById(adminId).orElse(null);
    }

    // 2. For logs display (kept for AdminController display)
    public List<?> getLogsByOperationType(String operationType) {
        if (operationType == null || operationType.isEmpty()) {
            return operationLogRepository.findAllByOrderByTimestampDesc();
        }
        return operationLogRepository.findByOperationTypeOrderByTimestampDesc(operationType);
    }

    // 3. For files list
    public List<AdminFile> getAllAdminFiles() {
        return adminFileRepository.findAll();
    }

    // 4. For encrypt+download  
    public byte[] encryptAndDownload(Long fileId) throws IOException {
        byte[] plainBytes = getFileBytes(fileId);
        return encryptService.encryptFileBytes(plainBytes);
    }

    // 5. Encrypted filename
    public String getEncryptedFileName(Long fileId) {
        return getFileName(fileId).replace(".xlsx", ".xlsx.enc");
    }

    // 6. For decrypt Excel
    public byte[] decryptExcelFile(byte[] encryptedBytes, String originalName) {
    	  //  VALIDATION
        if (originalName == null || !originalName.toLowerCase().endsWith(".enc")) {
            throw new IllegalArgumentException("Only .enc files can be decrypted. This is not an encrypted file.");
        }
        return encryptService.decryptFileBytes(encryptedBytes);
    }

    public String getDecryptedFileName(String originalName) {
        if (originalName == null) return "decrypted.xlsx";
        if (originalName.endsWith(".enc")) {
            return originalName.substring(0, originalName.length() - 4);
        }
        return originalName;
    }
}
