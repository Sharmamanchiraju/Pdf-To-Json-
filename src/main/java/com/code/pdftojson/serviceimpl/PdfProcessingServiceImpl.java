package com.code.pdftojson.serviceimpl;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.code.pdftojson.service.PdfProcessingService;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.util.LoadLibs;

@Service
public class PdfProcessingServiceImpl implements PdfProcessingService {

    @Override
    public Map<String, String> processPdf(MultipartFile file) throws Exception {

        try (InputStream inputStream = file.getInputStream();
             PDDocument document = PDDocument.load(inputStream)) {

            PDFTextStripper stripper = new PDFTextStripper();
            String extractedText = stripper.getText(document);

            String ocrText = extractTextUsingOCR(document);
            String finalText = extractedText;

            if (finalText == null || finalText.trim().length() < 50) {
                finalText = ocrText;
            }

            return parseKeyValue(finalText);
        }
    }

    private Map<String, String> parseKeyValue(String text) {

        Map<String, String> map = new HashMap<>();

        if (text == null) {
            return map;
        }

        for (String line : text.split("\\n")) {
            if (line.contains(":")) {
                String[] parts = line.split(":", 2);
                map.put(parts[0].trim(), parts[1].trim());
            }
        }
        return map;
    }

    private String extractTextUsingOCR(PDDocument document) throws Exception {

        PDFRenderer renderer = new PDFRenderer(document);

        Tesseract tesseract = new Tesseract();
        File tessDataFolder = LoadLibs.extractTessResources("tessdata");
        tesseract.setDatapath(tessDataFolder.getAbsolutePath());
        tesseract.setLanguage("eng");

        StringBuilder ocrText = new StringBuilder();

        for (int page = 0; page < document.getNumberOfPages(); page++) {

            BufferedImage image = renderer.renderImageWithDPI(page, 300);

            // ✅ PURE JAVA preprocessing (NO OpenCV, NO native libs)
            BufferedImage processedImage = preprocessImage(image);

            if (processedImage.getWidth() > 0 && processedImage.getHeight() > 0) {
                ocrText.append(tesseract.doOCR(processedImage)).append("\n");
            }
        }

        return ocrText.toString();
    }

    private BufferedImage preprocessImage(BufferedImage image) {

        BufferedImage grayImage = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY
        );

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {

                int rgb = image.getRGB(x, y);

                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;

                int gray = (r + g + b) / 3;

                int binary = gray > 140 ? 255 : 0;
                int newRgb = (binary << 16) | (binary << 8) | binary;

                grayImage.setRGB(x, y, newRgb);
            }
        }
        return grayImage;
    }
}
