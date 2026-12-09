package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Calculates student registry metrics for Variant 6 polymorphically from {@link Learner} entities
 * and formats/writes reports.
 */
public final class StudentReportService {

    private StudentReportService() {
    }

    /**
     * Aggregated statistics for valid learner records.
     *
     * @param validCount       number of valid learner records
     * @param averageScore     arithmetic mean of average scores (0.0 if none)
     * @param maxScore         highest average score (0.0 if none)
     * @param scholarshipCount number of learners receiving a scholarship
     * @param averageRating    arithmetic mean of polymorphic ratings (0.0 if none)
     * @param maxRating        highest polymorphic rating (0.0 if none)
     */
    public record StudentMetrics(
            int validCount,
            double averageScore,
            double maxScore,
            int scholarshipCount,
            double averageRating,
            double maxRating) {

        /**
         * Preserves backward compatibility with 4-argument calls from Lab 01/02.
         */
        public StudentMetrics(
                int validCount,
                double averageScore,
                double maxScore,
                int scholarshipCount) {
            this(validCount, averageScore, maxScore, scholarshipCount, averageScore, maxScore);
        }
    }

    /**
     * Computes Variant 6 metrics polymorphically across {@link Learner} subtypes
     * without type branching.
     *
     * @param learners list of validated learner entities
     * @return computed {@link StudentMetrics}
     */
    public static StudentMetrics calculate(List<? extends Learner> learners) {
        Objects.requireNonNull(learners, "learners must not be null");

        if (learners.isEmpty()) {
            return new StudentMetrics(0, 0.0, 0.0, 0, 0.0, 0.0);
        }

        int validCount = learners.size();
        double totalScore = 0.0;
        double maxScore = Double.NEGATIVE_INFINITY;
        double totalRating = 0.0;
        double maxRating = Double.NEGATIVE_INFINITY;
        int scholarshipCount = 0;

        for (Learner learner : learners) {
            GradeScholarship entry = learner.toGradeScholarship();
            totalScore += entry.average();
            maxScore = Math.max(maxScore, entry.average());
            if (entry.scholarship()) {
                scholarshipCount++;
            }

            double rating = learner.calculateRating();
            totalRating += rating;
            maxRating = Math.max(maxRating, rating);
        }

        return new StudentMetrics(
                validCount,
                totalScore / validCount,
                maxScore,
                scholarshipCount,
                totalRating / validCount,
                maxRating);
    }

    /**
     * Formats the summary report in a locale-independent way.
     *
     * @param metrics calculated metrics
     * @param errors  validation error messages with line numbers
     * @return formatted report text ready for console and file output
     */
    public static String formatReport(StudentMetrics metrics, List<String> errors) {
        Objects.requireNonNull(metrics, "metrics must not be null");
        Objects.requireNonNull(errors, "errors must not be null");

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "=== Звіт: Реєстр студентів ===%n"));
        sb.append(String.format(Locale.ROOT, "%-28s %10s%n", "Показник", "Значення"));
        sb.append(String.format(Locale.ROOT, "%-28s %10d%n", "Коректних записів:", metrics.validCount()));
        sb.append(String.format(Locale.ROOT, "%-28s %10.2f%n", "Середній бал:", metrics.averageScore()));
        sb.append(String.format(Locale.ROOT, "%-28s %10.2f%n", "Найбільший бал:", metrics.maxScore()));
        sb.append(String.format(Locale.ROOT, "%-28s %10d%n", "Кількість стипендіатів:", metrics.scholarshipCount()));

        if (metrics.validCount() == 0) {
            sb.append(String.format(Locale.ROOT, "Увага: коректних записів не знайдено.%n"));
        }

        sb.append(String.format(Locale.ROOT, "Помилок обробки: %d%n", errors.size()));
        for (String error : errors) {
            sb.append(String.format(Locale.ROOT, " - %s%n", error));
        }
        return sb.toString();
    }

    /**
     * Writes the formatted report text to the specified path in UTF-8.
     *
     * @param output destination file path
     * @param report formatted report content
     * @throws IOException if the directory or file cannot be written
     */
    public static void writeReport(Path output, String report) throws IOException {
        Objects.requireNonNull(output, "output must not be null");
        Objects.requireNonNull(report, "report must not be null");

        Path parent = output.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(output, report, StandardCharsets.UTF_8);
    }
}