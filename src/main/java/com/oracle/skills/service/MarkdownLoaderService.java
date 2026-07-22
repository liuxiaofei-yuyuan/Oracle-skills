package com.oracle.skills.service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class MarkdownLoaderService {

//    public PdfPage load(File file) {
//
//        try {
//
//            String text = Files.readString(
//                    file.toPath(),
//                    StandardCharsets.UTF_8);
//
//            PdfPage page = new PdfPage();
//            page.setPageNumber(1);
//            page.setContent(text);
//
//            return page;
//
//        } catch (Exception e) {
//
//            throw new RuntimeException(
//                    "Markdown解析失败：" + file.getName(),
//                    e);
//
//        }
//
//    }
    
    public List<PdfPage> load(File file) {

        try {

            String text = Files.readString(
                    file.toPath(),
                    StandardCharsets.UTF_8);

            PdfPage page = new PdfPage();
            page.setPageNumber(1);
            page.setContent(text);

            List<PdfPage> pages = new ArrayList<>();
            pages.add(page);

            return pages;

        } catch (Exception e) {

            throw new RuntimeException("Markdown解析失败", e);

        }

    }

}