package com.poetry.forum.dto.response;

import lombok.Data;

import java.util.List;

/**
 * 格律检查响应
 */
@Data
public class MetricalCheckResponse {

    private String originalContent;

    private Boolean isMetricalCorrect;

    private Integer score;

    private MetricalAnalysis analysis;

    private List<String> suggestions;

    @Data
    public static class MetricalAnalysis {

        private ToneAnalysis toneAnalysis;

        private RhymeAnalysis rhymeAnalysis;

        private ParallelismAnalysis parallelismAnalysis;

        @Data
        public static class ToneAnalysis {

            private Boolean isCorrect;

            private List<LineTone> lineTones;

            private List<String> errors;
        }

        @Data
        public static class RhymeAnalysis {

            private Boolean isCorrect;

            private List<String> rhymeWords;

            private String rhymeScheme;

            private List<String> errors;
        }

        @Data
        public static class ParallelismAnalysis {

            private Boolean isCorrect;

            private String couplet1;

            private String couplet2;

            private List<String> comments;
        }
    }

    @Data
    public static class LineTone {

        private String sentence;

        private String tonePattern;

        private Boolean isCorrect;

        private List<Integer> errorPositions;
    }
}
