package com.urldownloader.util;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalysisResult {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private long totalRows;
    private List<String> columnNames = new ArrayList<>();
    private List<ColumnProfile> columnProfiles = new ArrayList<>();
    private List<ColumnGroupStats> groupStats = new ArrayList<>();

    public long getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(long totalRows) {
        this.totalRows = totalRows;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }

    public void setColumnNames(List<String> columnNames) {
        this.columnNames = columnNames;
    }

    public List<ColumnProfile> getColumnProfiles() {
        return columnProfiles;
    }

    public void setColumnProfiles(List<ColumnProfile> columnProfiles) {
        this.columnProfiles = columnProfiles;
    }

    public List<ColumnGroupStats> getGroupStats() {
        return groupStats;
    }

    public void setGroupStats(List<ColumnGroupStats> groupStats) {
        this.groupStats = groupStats;
    }

    public String toSummaryString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Total rows: ").append(totalRows).append("\n\n");
        sb.append("Column profiles:\n");
        for (ColumnProfile profile : columnProfiles) {
            sb.append("- ").append(profile.getName()).append("\n");
            sb.append("    Type: ").append(profile.getType()).append("\n");
            sb.append("    Non-empty: ").append(profile.getTotalValues()).append("\n");
            sb.append("    Empty: ").append(profile.getEmptyValues()).append("\n");
            sb.append("    Distinct: ").append(profile.getDistinctCount()).append("\n");
            if (profile.getType() == ColumnType.NUMBER) {
                appendNumberStats(sb, profile);
            } else if (profile.getType() == ColumnType.STRING) {
                appendStringStats(sb, profile);
            } else if (profile.getType() == ColumnType.DATE) {
                appendDateStats(sb, profile);
            }
            sb.append("\n");
        }

        if (!groupStats.isEmpty()) {
            sb.append("Group-by summary:\n");
            for (ColumnGroupStats stats : groupStats) {
                sb.append("==== GROUP BY ").append(stats.getColumnName()).append(" ====\n");
                List<Map.Entry<String, ColumnGroupStats.GroupValueStats>> topValues =
                        stats.getValueStats().entrySet().stream()
                                .sorted(Map.Entry.<String, ColumnGroupStats.GroupValueStats>comparingByValue(
                                        Comparator.comparingLong(ColumnGroupStats.GroupValueStats::getRowCount)).reversed())
                                .limit(10)
                                .collect(Collectors.toList());
                for (Map.Entry<String, ColumnGroupStats.GroupValueStats> entry : topValues) {
                    ColumnGroupStats.GroupValueStats valueStats = entry.getValue();
                    sb.append(entry.getKey()).append(" : rows=").append(valueStats.getRowCount());
                    if (columnNames != null && !columnNames.isEmpty()) {
                        for (Map.Entry<Integer, Double> numericEntry : valueStats.getNumericSumsByIndex().entrySet()) {
                            int index = numericEntry.getKey();
                            if (index >= 0 && index < columnProfiles.size()
                                    && columnProfiles.get(index).getType() == ColumnType.NUMBER) {
                                sb.append(", sum(").append(columnNames.get(index)).append(")=")
                                        .append(formatDouble(numericEntry.getValue()));
                            }
                        }
                    }
                    sb.append("\n");
                }
                sb.append("\n");
            }
        }

        return sb.toString().trim();
    }

    private void appendNumberStats(StringBuilder sb, ColumnProfile profile) {
        sb.append("    Min: ").append(formatDouble(profile.getMinNumber())).append("\n");
        sb.append("    Max: ").append(formatDouble(profile.getMaxNumber())).append("\n");
        sb.append("    Avg: ").append(formatDouble(profile.getAverageNumber())).append("\n");
    }

    private void appendStringStats(StringBuilder sb, ColumnProfile profile) {
        sb.append("    Min length: ").append(valueOrDash(profile.getMinLength())).append("\n");
        sb.append("    Max length: ").append(valueOrDash(profile.getMaxLength())).append("\n");
        sb.append("    Avg length: ").append(formatDouble(profile.getAverageLength())).append("\n");
    }

    private void appendDateStats(StringBuilder sb, ColumnProfile profile) {
        String minDate = profile.getMinDate() == null ? "-" : DATE_FORMATTER.format(profile.getMinDate());
        String maxDate = profile.getMaxDate() == null ? "-" : DATE_FORMATTER.format(profile.getMaxDate());
        sb.append("    Min date: ").append(minDate).append("\n");
        sb.append("    Max date: ").append(maxDate).append("\n");
    }

    private String valueOrDash(Number value) {
        return value == null ? "-" : value.toString();
    }

    private String formatDouble(Double value) {
        if (value == null) {
            return "-";
        }
        return String.format(Locale.US, "%.2f", value);
    }
}
