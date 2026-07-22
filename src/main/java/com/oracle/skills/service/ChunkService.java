package com.oracle.skills.service;

import java.util.ArrayList;
import java.util.List;

public class ChunkService {

    /**
     * 每个Chunk最大字符数
     */
    private final int chunkSize;

    /**
     * 重叠字符数
     */
    private final int overlap;

    public ChunkService() {
        this(500, 100);
    }

    public ChunkService(int chunkSize, int overlap) {

        if (chunkSize <= 0) {
            throw new IllegalArgumentException("chunkSize must > 0");
        }

        if (overlap >= chunkSize) {
            throw new IllegalArgumentException("overlap must < chunkSize");
        }

        this.chunkSize = chunkSize;
        this.overlap = overlap;
    }

    /**
     * 文本切分
     */
    public List<String> split(String text) {

        List<String> result = new ArrayList<>();

        if (text == null) {
            return result;
        }

        text = normalize(text);

        if (text.isEmpty()) {
            return result;
        }

        int start = 0;

        while (start < text.length()) {

            int end = Math.min(start + chunkSize, text.length());

            // 优先在自然边界结束
            if (end < text.length()) {

                int boundary = findBoundary(text, end);

                if (boundary > start) {
                    end = boundary;
                }
            }

            String chunk = text.substring(start, end).trim();

            if (!chunk.isEmpty()) {
                result.add(chunk);
            }

            if (end >= text.length()) {
                break;
            }

            start = end - overlap;

            if (start < 0) {
                start = 0;
            }
        }

        return result;
    }

    /**
     * 查找自然边界
     */
    private int findBoundary(String text, int end) {

        int min = Math.max(0, end - 80);

        for (int i = end; i >= min; i--) {

            char c = text.charAt(i);

            if (c == '。'
                    || c == '！'
                    || c == '？'
                    || c == '.'
                    || c == ';'
                    || c == '；'
                    || c == '\n') {

                return i + 1;
            }
        }

        return end;
    }

    /**
     * 清洗文本
     */
    private String normalize(String text) {

        return text

                .replace("\r", "")

                .replace("\t", " ")

                .replaceAll(" +", " ")

                .replaceAll("\n{3,}", "\n\n")

                .trim();
    }

}