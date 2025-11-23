package com.urldownloader.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ColumnProfile {

    private static final int DISTINCT_SAMPLE_LIMIT = 5000;
    private static final DateTimeFormatter[] DATE_FORMATS = new DateTimeFormatter[]{
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("M/d/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy")
    };

    private final String name;
    private ColumnType type = ColumnType.UNKNOWN;

    private long totalValues;
    private long emptyValues;
    private long distinctCount;
    private final Set<String> distinctSample = new LinkedHashSet<>();

    // numeric stats
    private Double minNumber;
    private Double maxNumber;
    private double sumNumber;
    private long numericValueCount;

    // string stats
    private Integer minLength;
    private Integer maxLength;
    private long sumLength;
    private long stringValueCount;

    // date stats
    private LocalDate minDate;
    private LocalDate maxDate;
    private long dateValueCount;

    public ColumnProfile(String name) {
        this.name = name;
    }

    public void update(String rawValue) {
        String value = rawValue == null ? "" : rawValue.trim();
        if (value.isEmpty()) {
            emptyValues++;
            return;
        }
        totalValues++;
        trackDistinct(value);

        Double numeric = tryParseDouble(value);
        if (numeric != null) {
            updateNumericStats(numeric);
        }

        LocalDate date = null;
        if (numeric == null) {
            date = tryParseDate(value);
            if (date != null) {
                updateDateStats(date);
            }
        }

        if (numeric == null && date == null) {
            updateStringStats(value);
        }

        resolveColumnType();
    }

    private void trackDistinct(String value) {
        if (distinctSample.contains(value)) {
            return;
        }
        distinctCount++;
        if (distinctSample.size() < DISTINCT_SAMPLE_LIMIT) {
            distinctSample.add(value);
        }
    }

    private void updateNumericStats(Double numeric) {
        numericValueCount++;
        sumNumber += numeric;
        if (minNumber == null || numeric < minNumber) {
            minNumber = numeric;
        }
        if (maxNumber == null || numeric > maxNumber) {
            maxNumber = numeric;
        }
    }

    private void updateStringStats(String value) {
        int len = value.length();
        stringValueCount++;
        sumLength += len;
        if (minLength == null || len < minLength) {
            minLength = len;
        }
        if (maxLength == null || len > maxLength) {
            maxLength = len;
        }
    }

    private void updateDateStats(LocalDate date) {
        dateValueCount++;
        if (minDate == null || date.isBefore(minDate)) {
            minDate = date;
        }
        if (maxDate == null || date.isAfter(maxDate)) {
            maxDate = date;
        }
    }

    private void resolveColumnType() {
        if (stringValueCount > 0) {
            type = ColumnType.STRING;
        } else if (numericValueCount > 0 && dateValueCount == 0) {
            type = ColumnType.NUMBER;
        } else if (dateValueCount > 0 && numericValueCount == 0) {
            type = ColumnType.DATE;
        } else if (numericValueCount > 0 && dateValueCount > 0) {
            type = numericValueCount >= dateValueCount ? ColumnType.NUMBER : ColumnType.DATE;
        } else {
            type = ColumnType.UNKNOWN;
        }
    }

    private Double tryParseDouble(String value) {
        try {
            if (value.isEmpty()) {
                return null;
            }
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate tryParseDate(String value) {
        for (DateTimeFormatter formatter : DATE_FORMATS) {
            try {
                return LocalDate.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
                // next format
            }
        }
        return null;
    }

    public boolean isCategorical() {
        return type == ColumnType.STRING && distinctCount > 0 && distinctCount <= DISTINCT_SAMPLE_LIMIT;
    }

    public String getName() {
        return name;
    }

    public ColumnType getType() {
        return type;
    }

    public long getTotalValues() {
        return totalValues;
    }

    public long getEmptyValues() {
        return emptyValues;
    }

    public long getDistinctCount() {
        return distinctCount;
    }

    public List<String> getDistinctSample() {
        return Collections.unmodifiableList(new ArrayList<>(distinctSample));
    }

    public Double getMinNumber() {
        return minNumber;
    }

    public Double getMaxNumber() {
        return maxNumber;
    }

    public Double getAverageNumber() {
        if (numericValueCount == 0) {
            return null;
        }
        return sumNumber / numericValueCount;
    }

    public long getNumericValueCount() {
        return numericValueCount;
    }

    public Integer getMinLength() {
        return minLength;
    }

    public Integer getMaxLength() {
        return maxLength;
    }

    public Double getAverageLength() {
        if (stringValueCount == 0) {
            return null;
        }
        return sumLength / (double) stringValueCount;
    }

    public LocalDate getMinDate() {
        return minDate;
    }

    public LocalDate getMaxDate() {
        return maxDate;
    }
}
