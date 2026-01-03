# PDF to JSON Converter

A Spring Boot application that extracts text from PDF documents and converts structured data into JSON format. It features a hybrid extraction approach, utilizing both native PDF text stripping and Optical Character Extraction (OCR) as a fallback for scanned documents.

## 🚀 Features

-   **Hybrid Text Extraction**: Automatically chooses between native text extraction and OCR.
    -   **Native Extraction**: Uses Apache PDFBox for standard text-based PDFs (fast & accurate).
    -   **OCR Fallback**: Uses Tesseract (Tess4J) for scanned images or PDFs with minimal text content (< 50 characters).
-   **Image Preprocessing**: Includes a custom Pure Java implementation for image preprocessing (Grayscale + Binary Thresholding) to improve OCR accuracy without heavy external native dependencies like OpenCV.
-   **Key-Value Parsing**: Automatically parses lines with key-value pairs (separated by `:`) into a structured JSON response.
-   **REST API**: Simple HTTP interface for file uploads.

## 🛠️ Tech Stack

-   **Java 17**
-   **Spring Boot 3.5.9**
-   **Apache PDFBox 2.0.30** (PDF Parsing)
-   **Tess4J 5.11.0** (Tesseract OCR wrapper)
-   **Maven** (Build tool)

## 📋 Prerequisites

-   Java Development Kit (JDK) 17 or higher
-   Maven (or use the included `mvnw` wrapper)
-   **Tesseract Data**: The application expects Tesseract data files. The `Tess4J` library usually handles extraction of `tessdata` resources automatically.

## ⚙️ Installation & Running

1.  **Clone the repository** (if applicable) or navigate to the project directory.

2.  **Build the project**:
    ```bash
    ./mvnw clean install
    ```

3.  **Run the application**:
    ```bash
    ./mvnw spring-boot:run
    ```
    The application will start on port `8080` (default).

## 🔌 API Documentation

### Extract Data from PDF

**Endpoint:** `POST /api/pdf/extract`

**Description:** Uploads a PDF file, processes it, and returns extracted key-value pairs as JSON.

**Request:**
-   **Headers**: `Content-Type: multipart/form-data`
-   **Body**: form-data
    -   `file`: The PDF file to be processed.

**Example Request (cURL):**
```bash
curl -X POST -F "file=@/path/to/invoice.pdf" http://localhost:8080/api/pdf/extract
```

**Example Response:**
```json
{
  "Invoice Number": "INV-2024-001",
  "Date": "2024-01-01",
  "Total Amount": "Rs. 5000",
  "Vendor": "ABC Corp"
}
```
*(Note: The response depends on the lines containing `:` in the PDF content)*

## 📂 Project Structure

```
src/main/java/com/code/pdftojson/
├── controller/
│   └── PdfUploadController.java      # REST API Endpoint
├── service/
│   └── PdfProcessingService.java     # Service Interface
├── serviceimpl/
│   └── PdfProcessingServiceImpl.java # Core Logic (PDFBox + OCR + Image Processing)
├── util/
│   └── EntityExtractorUtil.java      # Utility for Regex Extraction (available for extension)
└── PdftojsonApplication.java         # Main Application Class
```

## 🧩 How It Works

1.  **Upload**: User uploads a PDF via the API.
2.  **Check**: The service attempts to strip text using PDFBox.
3.  **Decision**:
    -   If valid text is found, it is used directly.
    -   If text is null or length is < 50 chars, the system renders PDF pages as images.
4.  **Preprocessing (if OCR)**: Images are converted to Grayscale and binarized (High contrast) using pixel-level manipulation to ensure Tesseract can read them accurately.
5.  **OCR**: Tesseract reads the text from the processed images.
6.  **Parsing**: The resulting text (from either source) is split by newlines. Lines containing colons (`:`) are split into Key and Value pairs.
7.  **Response**: A JSON map of the extracted keys and values is returned.
