package com.example.rag.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;

/**
 * Utility class for extracting text from PDF files.
 */
@Component
public class PdfExtractor {

    /**
     * Extract all text from a PDF file.
     * 
     * @param filePath Path to the PDF file
     * @return Extracted text from all pages
     * @throws IOException If PDF cannot be read
     */
    public String extractText(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("PDF file not found: " + filePath);
        }

        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    /**
     * Extract text from specific page range.
     * 
     * @param filePath  Path to the PDF file
     * @param startPage Starting page (1-indexed)
     * @param endPage   Ending page (1-indexed, inclusive)
     * @return Extracted text from specified pages
     * @throws IOException If PDF cannot be read
     */
    public String extractTextByPageRange(String filePath, int startPage, int endPage) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("PDF file not found: " + filePath);
        }

        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(startPage);
            stripper.setEndPage(endPage);
            return stripper.getText(document);
        }
    }

    /**
     * Get total number of pages in a PDF.
     * 
     * @param filePath Path to the PDF file
     * @return Total page count
     * @throws IOException If PDF cannot be read
     */
    public int getPageCount(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("PDF file not found: " + filePath);
        }

        try (PDDocument document = PDDocument.load(file)) {
            return document.getNumberOfPages();
        }
    }
}
