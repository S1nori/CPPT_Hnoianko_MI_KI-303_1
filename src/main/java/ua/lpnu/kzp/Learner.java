package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

/**
 * Abstract base class representing a learner in the student registry (Variant 6).
 */
public abstract class Learner {

    private static final String DELIMITER = ";";
    private static final int EXPECTED_FIELDS = 5;
    private static final int MASTER_MIN_COURSE = 5;

    private final String name;
    private final String group;
    private final int course;
    private final double average;
    private final boolean scholarship;
    private final StudyStatus status;

    /**
     * Creates a validated learner entity.
     *
     * @param name        learner full name (non-null, non-blank)
     * @param group       academic group code (non-null, non-blank)
     * @param course      study year/course (strictly positive)
     * @param average     grade point average (non-negative finite number)
     * @param scholarship whether the learner receives a scholarship
     */
    protected Learner(
            String name,
            String group,
            int course,
            double average,
            boolean scholarship) {
        this(
                validateRequiredText(name, "ПІБ студента не може бути null"),
                validateRequiredText(group, "Шифр групи не може бути null"),
                validateCourse(course),
                validateAverage(average),
                scholarship,
                StudyStatus.fromScholarship(scholarship),
                true);
    }

    private Learner(
            String name,
            String group,
            int course,
            double average,
            boolean scholarship,
            StudyStatus status,
            boolean validated) {
        this.name = name;
        this.group = group;
        this.course = course;
        this.average = average;
        this.scholarship = scholarship;
        this.status = status;
    }

    private static String validateRequiredText(String value, String nullMessage) {
        Objects.requireNonNull(value, nullMessage);
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(
                    "порожнє обов'язкове текстове поле (ПІБ або група)");
        }
        return trimmed;
    }

    private static int validateCourse(int course) {
        if (course <= 0) {
            throw new IllegalArgumentException(
                    "номер курсу має бути додатним цілим числом");
        }
        return course;
    }

    private static double validateAverage(double average) {
        if (Double.isNaN(average) || Double.isInfinite(average) || average < 0.0) {
            throw new IllegalArgumentException(
                    "середній бал не може бути від'ємним");
        }
        return average;
    }

    /**
     * Parses a CSV line in format {@code name;group;course;average;scholarship}
     * into a concrete {@link Learner} subtype ({@link Bachelor} for courses 1–4,
     * {@link Master} for courses 5+).
     *
     * @param line raw CSV line
     * @return validated {@link Learner} subtype instance
     * @throws IllegalArgumentException if the structure, field types, or invariants are invalid
     */
    public static Learner fromCsv(String line) {
        Objects.requireNonNull(line, "Рядок не може бути null");
        if (line.isBlank()) {
            throw new IllegalArgumentException("порожній рядок");
        }

        String[] fields = line.split(DELIMITER, -1);
        if (fields.length != EXPECTED_FIELDS) {
            throw new IllegalArgumentException(
                    "очікується %d полів, отримано %d"
                            .formatted(EXPECTED_FIELDS, fields.length));
        }

        String name = fields[0].trim();
        String group = fields[1].trim();
        if (name.isEmpty() || group.isEmpty()) {
            throw new IllegalArgumentException(
                    "порожнє обов'язкове текстове поле (ПІБ або група)");
        }

        int course;
        double average;
        try {
            course = Integer.parseInt(fields[2].trim());
            average = Double.parseDouble(fields[3].trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "числове поле має помилковий формат", exception);
        }

        String scholarshipRaw = fields[4].trim();
        if (!"true".equalsIgnoreCase(scholarshipRaw)
                && !"false".equalsIgnoreCase(scholarshipRaw)) {
            throw new IllegalArgumentException(
                    "поле стипендії має бути true або false");
        }
        boolean scholarship = Boolean.parseBoolean(scholarshipRaw);

        if (course >= MASTER_MIN_COURSE) {
            return new Master(name, group, course, average, scholarship);
        }
        return new Bachelor(name, group, course, average, scholarship);
    }

    /**
     * Computes the polymorphic academic rating specific to the concrete subtype.
     *
     * @return calculated rating score
     */
    public abstract double calculateRating();

    /**
     * Returns the learner's full name.
     *
     * @return full name
     */
    public final String getName() {
        return name;
    }

    /**
     * Returns the learner's academic group.
     *
     * @return group code
     */
    public final String getGroup() {
        return group;
    }

    /**
     * Returns the learner's study course.
     *
     * @return positive course number
     */
    public final int getCourse() {
        return course;
    }

    /**
     * Returns the learner's average grade.
     *
     * @return non-negative average score
     */
    public final double getAverage() {
        return average;
    }

    /**
     * Returns whether the learner receives a scholarship.
     *
     * @return {@code true} if receiving a scholarship, {@code false} otherwise
     */
    public final boolean isScholarship() {
        return scholarship;
    }

    /**
     * Returns the learner's {@link StudyStatus}.
     *
     * @return study status enum constant
     */
    public final StudyStatus getStatus() {
        return status;
    }

    /**
     * Returns an immutable {@link GradeScholarship} record for this learner.
     *
     * @return grade and scholarship pair
     */
    public final GradeScholarship toGradeScholarship() {
        return new GradeScholarship(average, scholarship);
    }

    /**
     * Compares learners by concrete subtype and core registry fields.
     *
     * @param other object to compare with
     * @return {@code true} if logically equal
     */
    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Learner learner = (Learner) other;
        return course == learner.course
                && Double.compare(average, learner.average) == 0
                && scholarship == learner.scholarship
                && status == learner.status
                && name.equals(learner.name)
                && group.equals(learner.group);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return hash code
     */
    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), name, group, course, average, scholarship, status);
    }

    /**
     * Returns a formatted, locale-independent description of the learner.
     *
     * @return formatted learner string
     */
    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "%s (%s, %d курс, %s): середній бал %.2f, рейтинг %.2f",
                name,
                group,
                course,
                status.label(),
                average,
                calculateRating());
    }
}
