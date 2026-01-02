package com.anu.encrypttool.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.anu.encrypttool.model.OperationLog;
import com.anu.encrypttool.repository.OperationLogRepository;
import com.anu.encrypttool.service.EncryptService;

import jakarta.servlet.http.HttpSession;

@Controller
public class EncryptController {

    @Autowired
    private EncryptService encryptService;

    @Autowired
    private OperationLogRepository operationLogRepository;

    // ---------- TEXT ENCRYPT / DECRYPT ----------

    @GetMapping("/encrypt")
    public String showEncryptForm() {
        return "encrypt-form";
    }

    @PostMapping("/encrypt")
    public String doEncrypt(@RequestParam("plainText") String plainText,
                            Model model,
                            HttpSession session) {

        Long userId = (Long) session.getAttribute("loggedInUserId");
        if (userId == null) {
            return "login-form";
        }

        String cipher = encryptService.encrypt(plainText);

        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setOperationType("TEXT_ENCRYPT");
        log.setTimestamp(LocalDateTime.now());
        log.setStatus("SUCCESS");
        log.setDetails("Text encrypted via web form");
        operationLogRepository.save(log);

        model.addAttribute("plainText", plainText);
        model.addAttribute("cipherText", cipher);
        return "encrypt-form";
    }

    @PostMapping("/decrypt")
    public String doDecrypt(@RequestParam("cipherText") String cipherText,
                            Model model,
                            HttpSession session) {

        Long userId = (Long) session.getAttribute("loggedInUserId");
        if (userId == null) {
            return "login-form";
        }

        String plain = encryptService.decrypt(cipherText);

        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setOperationType("TEXT_DECRYPT");
        log.setTimestamp(LocalDateTime.now());
        log.setStatus("SUCCESS");
        log.setDetails("Text decrypted via web form");
        operationLogRepository.save(log);

        model.addAttribute("cipherText", cipherText);
        model.addAttribute("plainText", plain);
        return "encrypt-form";
    }

    // ---------- SIMPLE FILE ENCRYPT / DECRYPT (NO DB TABLE) ----------

    // show the simple file page
    @GetMapping("/files")
    public String showFileEncryptPage(HttpSession session) {
        Long userId = (Long) session.getAttribute("loggedInUserId");
        if (userId == null) {
            return "login-form";
        }
        return "file-encrypt";
    }

    // handle both "Encrypt & Download" and "Decrypt & Download"
    @PostMapping("/file/encrypt")
    public ResponseEntity<byte[]> handleFileEncryptDecrypt(
            @RequestParam("file") MultipartFile file,
            @RequestParam("action") String action,
            HttpSession session) throws Exception {

        Long userId = (Long) session.getAttribute("loggedInUserId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, "/login")
                    .build();
        }

        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        byte[] inputBytes = file.getBytes();
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            originalName = "file";
        }

        byte[] outputBytes;
        String downloadName;
        String operationType;
        String details;

        if ("encrypt".equals(action)) {
            outputBytes = encryptService.encryptFileBytes(inputBytes);
            downloadName = "enc_" + originalName;
            operationType = "FILE_ENCRYPT";
            details = "File encrypted: " + originalName;
        } else if ("decrypt".equals(action)) {
        	// VALIDATION 
        	if (!originalName.startsWith("enc_")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)          
                    .body("ERROR: Select file with enc_ prefix for decryption".getBytes());
            }
            outputBytes = encryptService.decryptFileBytes(inputBytes);
            downloadName = originalName.startsWith("enc_")
                    ? originalName.substring(4)
                    : "decrypted_" + originalName;
            operationType = "FILE_DECRYPT";
            details = "File decrypted (uploaded): " + originalName;
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        // log this file operation
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setOperationType(operationType);
        log.setTimestamp(LocalDateTime.now());
        log.setStatus("SUCCESS");
        log.setDetails(details);
        operationLogRepository.save(log);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=" + downloadName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(outputBytes);
    }
}
