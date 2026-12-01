package ua.lpnu.kzp;

import java.util.Locale;

/**
 * Backward-compatible student entity from Lab 02 integrated into the {@link Learner} hierarchy.
 */
public final class Student extends Learner {

    /**
     * Creates a validated student registry record.
     *
     * @param name        student full name (non-null, non-blank)
     * @param group       academic group code (non-null, non-blank)
     * @param course      study year/course (strictly positive)
     * @param average     grade point average (non-negative finite number)
     * @param scholarship whether the student receives a scholarship
     */
    public Student(
            String name,
            String group,
            int course,
            double average,
            boolean scholarship) {
        super(name, group, course, average, scholarship);
    }

    /**
     * Parses a CSV line in format {@code name;group;course;average;scholarship} into a {@link Student}.
     *
     * @param line raw CSV line
     * @return validated {@link Student} instance
     */
    public static Student fromCsv(String line) {
        Learner parsed = Learner.fromCsv(line);
        return new Student(
                parsed.getName(),
                parsed.getGroup(),
                parsed.getCourse(),
                parsed.getAverage(),
                parsed.isScholarship());
    }

    @Override
    public double calculateRating() {
        return getAverage() * getStatus().ratingMultiplier();
    }

    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "%s (%s, %d курс): середній бал %.2f, стипендія: %s",
                getName(),
                getGroup(),
                getCourse(),
                getAverage(),
                isScholarship() ? "так" : "ні");
    }
}