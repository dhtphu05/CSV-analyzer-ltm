package com.urldownloader.util;

import java.util.LinkedHashMap;
import java.util.Map;

public class ColumnGroupStats {

    private String columnName;
    private Map<String, GroupValueStats> valueStats = new LinkedHashMap<>();

    public ColumnGroupStats() {
    }

    public ColumnGroupStats(String columnName, Map<String, GroupValueStats> valueStats) {
        this.columnName = columnName;
        this.valueStats = valueStats;
    }

    public String getColumnName() {
        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public Map<String, GroupValueStats> getValueStats() {
        return valueStats;
    }

    public void setValueStats(Map<String, GroupValueStats> valueStats) {
        this.valueStats = valueStats;
    }

    public static class GroupValueStats {
        private long rowCount;
        private final Map<Integer, Double> numericSumsByIndex = new LinkedHashMap<>();

        public long getRowCount() {
            return rowCount;
        }

        public void incrementRow() {
            rowCount++;
        }

        public Map<Integer, Double> getNumericSumsByIndex() {
            return numericSumsByIndex;
        }

        public void addNumericValue(int columnIndex, double value) {
            numericSumsByIndex.merge(columnIndex, value, Double::sum);
        }
    }
}
