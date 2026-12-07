package vn.iotstar.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.service.IStorageService;

import java.util.Map;
import java.util.UUID;

@RestController
public class FileUploadController {

    private final IStorageService storageService;

    public FileUploadController(IStorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping("/api/upload")
    public ResponseEntity<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        String filename = storageService.getStorageFilename(file, UUID.randomUUID().toString());
        storageService.store(file, filename);
        return ResponseEntity.ok(Map.of(
                "filename", filename,
                "url", "/images/" + filename
        ));
    }

    @GetMapping("/images/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        Resource file = storageService.loadAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }
}
