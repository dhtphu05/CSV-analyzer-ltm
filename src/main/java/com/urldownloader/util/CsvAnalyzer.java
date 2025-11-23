package com.urldownloader.util;

import com.urldownloader.model.dao.AnalysisJobDAO;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CsvAnalyzer {

    private static final int PROGRESS_BATCH_SIZE = 1000;

    private CsvAnalyzer() {
    }

    public static AnalysisResult analyze(File csvFile, int jobId, AnalysisJobDAO jobDAO, long expectedRows)
            throws IOException {
        if (csvFile == null || !csvFile.exists()) {
            throw new IOException("CSV không tồn tại");
        }
        expectedRows = Math.max(1, expectedRows);

        List<ColumnGroupStats> groupStats = new ArrayList<>();
        AnalysisResult result = new AnalysisResult();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(csvFile), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IOException("CSV không có dữ liệu");
            }
            String[] headers = Arrays.stream(headerLine.split(",", -1))
                    .map(String::trim)
                    .toArray(String[]::new);
            int columnCount = headers.length;
            ColumnProfile[] profiles = new ColumnProfile[columnCount];
            for (int i = 0; i < columnCount; i++) {
                profiles[i] = new ColumnProfile(headers[i]);
            }

            Map<Integer, Map<String, ColumnGroupStats.GroupValueStats>> groupMaps = new HashMap<>();
            long totalRows = 0;
            int batchCounter = 0;
            int lastPercent = 30;

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                totalRows++;
                String[] cols = line.split(",", -1);
                String[] values = new String[columnCount];
                Double[] numericValues = new Double[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    String value = i < cols.length ? cols[i].trim() : "";
                    values[i] = value;
                    numericValues[i] = parseDouble(value);
                }

                for (int i = 0; i < columnCount; i++) {
                    ColumnProfile profile = profiles[i];
                    profile.update(values[i]);

                    if (profile.isCategorical()) {
                        if (!values[i].isEmpty()) {
                            Map<String, ColumnGroupStats.GroupValueStats> map =
                                    groupMaps.computeIfAbsent(i, idx -> new LinkedHashMap<>());
                            ColumnGroupStats.GroupValueStats groupValueStats =
                                    map.computeIfAbsent(values[i], v -> new ColumnGroupStats.GroupValueStats());
                            groupValueStats.incrementRow();
                            for (int j = 0; j < columnCount; j++) {
                                if (numericValues[j] != null) {
                                    groupValueStats.addNumericValue(j, numericValues[j]);
                                }
                            }
                        }
                    } else {
                        groupMaps.remove(i);
                    }
                }

                batchCounter++;
                if (batchCounter >= PROGRESS_BATCH_SIZE) {
                    lastPercent = updateProgress(jobDAO, jobId, totalRows, expectedRows, lastPercent);
                    batchCounter = 0;
                }
            }

            if (batchCounter > 0) {
                lastPercent = updateProgress(jobDAO, jobId, totalRows, expectedRows, lastPercent);
            }

            result.setTotalRows(totalRows);
            result.setColumnNames(Arrays.asList(headers));
            result.setColumnProfiles(Arrays.asList(profiles));

            for (Map.Entry<Integer, Map<String, ColumnGroupStats.GroupValueStats>> entry : groupMaps.entrySet()) {
                ColumnProfile profile = profiles[entry.getKey()];
                if (!profile.isCategorical()) {
                    continue;
                }
                ColumnGroupStats stats = new ColumnGroupStats();
                stats.setColumnName(profile.getName());
                stats.setValueStats(entry.getValue());
                groupStats.add(stats);
            }
            result.setGroupStats(groupStats);
        }

        return result;
    }

    private static int updateProgress(AnalysisJobDAO jobDAO, int jobId, long processedRows,
                                       long expectedRows, int currentPercent) {
        if (jobDAO == null) {
            return currentPercent;
        }
        int percent = calculateAnalyzePercent(processedRows, expectedRows);
        if (percent > currentPercent) {
            jobDAO.updateStatusAndProgress(jobId, "PROCESSING", percent);
            return percent;
        }
        return currentPercent;
    }

    private static Double parseDouble(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static long countDataRows(File csvFile) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(csvFile), StandardCharsets.UTF_8))) {
            if (reader.readLine() == null) {
                return 0;
            }
            long count = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    count++;
                }
            }
            return count;
        }
    }

    private static int calculateAnalyzePercent(long processedRows, long expectedRows) {
        int percent = 30 + (int) ((processedRows * 70) / expectedRows);
        if (percent > 99) {
            return 99;
        }
        return Math.max(percent, 30);
    }
}
