package com.oracle.skills.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PdfLoaderService {

    /**
     * PDF按页读取
     */
    public List<PdfPage> load(File file) {

        List<PdfPage> pages = new ArrayList<PdfPage>();

        try (PDDocument document = Loader.loadPDF(file)) {

            PDFTextStripper stripper = new PDFTextStripper();

            int totalPages = document.getNumberOfPages();

            for (int i = 1; i <= totalPages; i++) {

                stripper.setStartPage(i);
                stripper.setEndPage(i);

                String text = stripper.getText(document);

                PdfPage page = new PdfPage();
                page.setPageNumber(i);
                page.setContent(text);

                pages.add(page);
            }

        } catch (Exception e) {
            throw new RuntimeException("PDF解析失败", e);
        }

        return pages;
    }
}