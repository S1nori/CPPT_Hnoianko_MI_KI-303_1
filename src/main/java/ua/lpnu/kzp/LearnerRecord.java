package ua.lpnu.kzp;

import java.util.List;
import java.util.Objects;

/**
 * Flat student registry record for CSV export and round-trip import (Variant 6).
 */
public final class LearnerRecord {

    @CsvColumn("ПІБ")
    private final String fullName;

    @CsvColumn("група")
    private final String group;

    @CsvColumn("курс")
    private final int studyYear;

    @CsvColumn("середній бал")
    private final double average;

    /**
     * Creates a validated flat student record.
     *
     * @param fullName  student full name (non-blank)
     * @param group     academic group code (non-blank)
     * @param studyYear year of study ({@code 1..6})
     * @param average   average grade ({@code 0.0..100.0})
     */
    public LearnerRecord(String fullName, String group, int studyYear, double average) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("ПІБ студента не може бути порожнім");
        }
        if (group == null || group.isBlank()) {
            throw new IllegalArgumentException("Назва групи не може бути порожньою");
        }
        if (studyYear < 1 || studyYear > 6) {
            throw new IllegalArgumentException("Курс навчання має бути в межах 1..6");
        }
        if (!Double.isFinite(average) || average < 0.0 || average > 100.0) {
            throw new IllegalArgumentException("Середній бал має бути в межах 0.0..100.0");
        }
        this.fullName = fullName;
        this.group = group;
        this.studyYear = studyYear;
        this.average = average;
    }

    /**
     * Converts a polymorphic {@link Learner} domain entity into a flat {@link LearnerRecord}.
     *
     * @param learner polymorphic learner instance
     * @return flat record suitable for CSV export
     */
    public static LearnerRecord fromLearner(Learner learner) {
        Objects.requireNonNull(learner, "learner must not be null");
        return new LearnerRecord(
                learner.getName(),
                learner.getGroup(),
                learner.getCourse(),
                learner.getAverage());
    }

    /**
     * Parses a single CSV line in deterministic field-name order
     * ({@code average, fullName, group, studyYear}).
     *
     * @param line single CSV record line
     * @return parsed {@link LearnerRecord}
     * @throws DataStorageException if the line format or field values are invalid
     */
    public static LearnerRecord fromCsv(String line) throws DataStorageException {
        List<String> fields = CsvParser.parse(line);
        return fromFields(fields);
    }

    /**
     * Builds a {@link LearnerRecord} from four parsed CSV fields ordered by Java field name:
     * {@code [average, fullName, group, studyYear]}.
     *
     * @param fields parsed column values
     * @return validated {@link LearnerRecord}
     * @throws DataStorageException if column count is not 4 or values fail validation
     */
    public static LearnerRecord fromFields(List<String> fields) throws DataStorageException {
        Objects.requireNonNull(fields, "fields must not be null");
        if (fields.size() != 4) {
            throw new DataStorageException(
                    "Очікується 4 поля CSV для запису студента, отримано: " + fields.size());
        }
        try {
            double parsedAverage = Double.parseDouble(fields.get(0).trim());
            String parsedFullName = fields.get(1);
            String parsedGroup = fields.get(2);
            int parsedStudyYear = Integer.parseInt(fields.get(3).trim());
            return new LearnerRecord(parsedFullName, parsedGroup, parsedStudyYear, parsedAverage);
        } catch (IllegalArgumentException exception) {
            throw new DataStorageException(
                    "Некоректні дані в CSV-рядку запису студента", exception);
        }
    }

    public String fullName() {
        return fullName;
    }

    public String group() {
        return group;
    }

    public int studyYear() {
        return studyYear;
    }

    public double average() {
        return average;
    }

    /**
     * Returns the Variant 6 round-trip business key ({@code fullName + group}).
     *
     * @return composite key string
     */
    public String roundTripKey() {
        return fullName + "|" + group;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LearnerRecord that)) {
            return false;
        }
        return studyYear == that.studyYear
                && Double.compare(average, that.average) == 0
                && fullName.equals(that.fullName)
                && group.equals(that.group);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fullName, group, studyYear, average);
    }

    @Override
    public String toString() {
        return "LearnerRecord{fullName='" + fullName
                + "', group='" + group
                + "', studyYear=" + studyYear
                + ", average=" + average + "}";
    }
}