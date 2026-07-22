package com.oracle.skills.service;

import com.oracle.skills.model.DocumentInfo;

import java.io.File;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;

public class DocumentService {

    /**
     * 扫描目录
     */
    public List<DocumentInfo> scan(File root) {

        List<DocumentInfo> docs = new ArrayList<>();

        if (root == null) {
            return docs;
        }

        if (!root.exists()) {
            return docs;
        }

        scan(root, docs);

        return docs;
    }

    private void scan(File dir,
                      List<DocumentInfo> docs) {

        File[] files = dir.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {

            if (file.isDirectory()) {

                scan(file, docs);

                continue;
            }

            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                continue;
            }

            DocumentInfo info = new DocumentInfo();

            info.setFile(file);

            info.setFileName(file.getName());

            info.setFileSize(file.length());

            info.setLastModified(file.lastModified());

            info.setDocumentId(md5(file));

            info.setKnowledgeType(parseKnowledgeType(file));

            docs.add(info);

        }

    }

    /**
     * 根据目录推断知识分类
     *
     * docs/oracle/19c.pdf
     * docs/mysql/mysql8.pdf
     */
    private String parseKnowledgeType(File file) {

        File parent = file.getParentFile();

        if (parent == null) {
            return "default";
        }

        return parent.getName().toLowerCase();

    }

    /**
     * 文档唯一ID
     */
    private String md5(File file) {

        try {

            MessageDigest md =
                    MessageDigest.getInstance("MD5");

            String text =
                    file.getAbsolutePath()
                            + file.length()
                            + file.lastModified();

            byte[] digest =
                    md.digest(text.getBytes("UTF-8"));

            Formatter formatter =
                    new Formatter();

            for (byte b : digest) {

                formatter.format("%02x", b);

            }

            String value =
                    formatter.toString();

            formatter.close();

            return value;

        } catch (Exception e) {

            throw new RuntimeException(e);

        }

    }

}