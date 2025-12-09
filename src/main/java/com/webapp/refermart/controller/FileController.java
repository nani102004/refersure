package com.webapp.refermart.controller;

import com.webapp.refermart.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static com.webapp.refermart.constant.SecurityConstants.FILE_ENDPOINT_PREFIX;

import java.util.Map;

@RestController
@RequestMapping(FILE_ENDPOINT_PREFIX)
public class FileController {

    private final FileService fileService;

    @Autowired
    public FileController(final FileService fileService) {
        this.fileService = fileService;
    }

    /**
     * Returns a pre-signed GET URL for downloading a file.
     * Requires the sanitized filename.
     */
    @GetMapping("/{filename}")
    public ResponseEntity<String> getUrl(@PathVariable String filename) {
        String url = fileService.generateGetPresignedUrl(filename);
        return ResponseEntity.ok(url);
    }

    /**
     * Generates a pre-signed PUT URL for uploading a file.
     */
    @PostMapping("/pre-signed-url")
    public ResponseEntity<Map<String, Object>> generatePresignedUrl(@RequestParam(name = "filename") final String fileName) {
        Map<String, Object> response = fileService.generatePutPresignedUrl(fileName);
        return ResponseEntity.ok(response);
    }

}
