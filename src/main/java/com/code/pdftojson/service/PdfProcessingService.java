package com.code.pdftojson.service;

import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

public interface PdfProcessingService {
    Map<String, String> processPdf(MultipartFile file) throws Exception;
}
