package com.code.pdftojson.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.code.pdftojson.service.PdfProcessingService;

@RestController
@RequestMapping("/api/pdf")
public class PdfUploadController {

    private final PdfProcessingService pdfProcessingService;

    public PdfUploadController(PdfProcessingService pdfProcessingService) {
        this.pdfProcessingService = pdfProcessingService;
    }
    @PostMapping("/extract")
    public ResponseEntity<Map<String, String>> extractPdf(
            @RequestParam("file") MultipartFile file) throws Exception {
        Map<String, String> result = pdfProcessingService.processPdf(file);
        return ResponseEntity.ok(result);
    }
}
