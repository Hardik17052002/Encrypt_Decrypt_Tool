package com.anu.encrypttool.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.anu.encrypttool.model.Admin;
import com.anu.encrypttool.service.FileService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {

    @Autowired
    private FileService fileService;

    // 1) Show login page
    @GetMapping("/admin/login")
    public String showAdminLogin() {
        return "admin-login";
    }

    // 2) Handle login form submit
    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam("usn") String usn,
                             @RequestParam("password") String password,
                             HttpSession session,
                             Model model) {

        // LOAD ADMIN FROM DATABASE, id = 1
        Admin admin = fileService.findAdminById(1L);  //SERVICE CALL

        if (admin != null
                && admin.getName().equals(usn)
                && admin.getPasswordHash().equals(password)) {
            session.setAttribute("loggedInAdminId", admin.getAdminId());
            session.setAttribute("loggedInAdminName", admin.getName());
            return "redirect:/admin/home";
        }

        model.addAttribute("loginError", "Invalid USN or password");
        return "admin-login";
    }

    // 3) Admin home (dashboard)
    @GetMapping("/admin/home")
    public String showAdminHome(HttpSession session) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        return "admin-home";
    }

    // 4) Logout
    @GetMapping("/admin/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    // 5) Show user operation logs (with filter)
    @GetMapping("/admin/logs")
    public String showAllUserLogs(
            @RequestParam(value = "operationType", required = false) String operationType,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) return "redirect:/admin/login";

        List<?> logs = fileService.getLogsByOperationType(operationType);  // SERVICE CALL
        model.addAttribute("logs", logs);
        model.addAttribute("operationType", operationType);
        return "admin-logs";
    }

    // 6) Export current filtered logs to Excel file
    @GetMapping("/admin/logs/export")
    public String exportLogs(
            @RequestParam(value = "operationType", required = false) String operationType,
            HttpSession session) throws IOException {

        if (!isAdmin(session)) return "redirect:/admin/login";
        
        fileService.exportLogsToFile(operationType);  // SERVICE CALL
        return "redirect:/admin/files";
    }

    // 7) My Files list
    @GetMapping("/admin/files")
    public String showAdminFiles(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        
        model.addAttribute("files", fileService.getAllAdminFiles());  //SERVICE CALL
        return "admin-files";
    }

    // 8) Download Excel as stored
    @GetMapping("/admin/files/{id}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id, HttpSession session) throws IOException {
        if (!isAdmin(session)) return ResponseEntity.status(403).build();
        
        byte[] bytes = fileService.getFileBytes(id);           
        String filename = fileService.getFileName(id);         
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bytes);
    }

    // 9) Encrypt stored Excel and download
    @GetMapping("/admin/files/{id}/encrypt-download")
    public ResponseEntity<byte[]> encryptAndDownload(@PathVariable("id") Long id, HttpSession session) throws IOException {
        if (!isAdmin(session)) return ResponseEntity.status(403).build();
        
        byte[] encryptedBytes = fileService.encryptAndDownload(id);     
        String filename = fileService.getEncryptedFileName(id);         
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(encryptedBytes);
    }

    // 10) Decrypt uploaded encrypted Excel
    @GetMapping("/admin/decrypt-excel")
    public String showDecryptExcelPage(HttpSession session) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        return "admin-decrypt-excel";
    }

    @PostMapping("/admin/decrypt-excel")
    public ResponseEntity<byte[]> handleDecryptExcel(@RequestParam("file") MultipartFile file,
                                                     HttpSession session) throws IOException {
        if (!isAdmin(session)) return ResponseEntity.status(403).build();

        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.TEXT_PLAIN)
                .body("ERROR: Please select a file.".getBytes());
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            originalName = "file";
        }

        //  VALIDATION
        if (!originalName.toLowerCase().endsWith(".enc")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.TEXT_PLAIN)
                .body("ERROR: Only .enc files can be decrypted. Select encrypted Excel file.".getBytes());
        }

        byte[] encryptedBytes = file.getBytes();
        byte[] decryptedBytes = fileService.decryptExcelFile(encryptedBytes, originalName);
        String downloadName = fileService.getDecryptedFileName(originalName);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(decryptedBytes);
    }

    private boolean isAdmin(HttpSession session) {
        return session.getAttribute("loggedInAdminId") != null;
    }

}
