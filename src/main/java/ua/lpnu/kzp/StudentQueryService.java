package ua.lpnu.kzp;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Declarative Stream API queries for the student registry domain (Variant 6).
 */
public final class StudentQueryService {

    /**
     * Minimum average score threshold for high-achieving learners in Variant 6.
     */
    public static final double HONOR_AVERAGE_THRESHOLD = 90.0;

    /**
     * Default limit for top-N learner queries.
     */
    public static final int DEFAULT_TOP_LIMIT = 5;

    /**
     * Composite comparator ordering learners by average score descending,
     * and by full name ascending as a tie-breaker.
     */
    public static final Comparator<Learner> BY_AVERAGE_DESC_THEN_NAME =
            Comparator.comparingDouble(Learner::getAverage)
                    .reversed()
                    .thenComparing(Learner::getName);

    private StudentQueryService() {
    }

    /**
     * Query 1 (filter): returns learners whose average score is not lower than {@code minAverage}.
     *
     * @param learners   source collection of polymorphic learners
     * @param minAverage inclusive minimum average threshold
     * @return unmodifiable list of matching learners in original order
     */
    public static List<Learner> filterByMinAverage(
            List<? extends Learner> learners,
            double minAverage) {
        if (Double.isNaN(minAverage)) {
            throw new IllegalArgumentException("Поріг балу не може бути NaN");
        }
        return streamOf(learners)
                .filter(learner -> learner.getAverage() >= minAverage)
                .map(learner -> (Learner) learner)
                .toList();
    }

    /**
     * Query 1 convenience method using the Variant 6 threshold ({@value #HONOR_AVERAGE_THRESHOLD}).
     *
     * @param learners source collection of polymorphic learners
     * @return unmodifiable list of learners with average score {@code >= 90.0}
     */
    public static List<Learner> findHonorLearners(List<? extends Learner> learners) {
        return filterByMinAverage(learners, HONOR_AVERAGE_THRESHOLD);
    }

    /**
     * Query 2 (map): extracts full names of all learners in encounter order.
     *
     * @param learners source collection of polymorphic learners
     * @return unmodifiable list of full names
     */
    public static List<String> mapToNames(List<? extends Learner> learners) {
        return streamOf(learners)
                .map(Learner::getName)
                .toList();
    }

    /**
     * Query 3 (groupingBy): counts learners per academic group in deterministic key order.
     *
     * @param learners source collection of polymorphic learners
     * @return map associating each academic group code with its learner count
     */
    public static Map<String, Long> countByGroup(List<? extends Learner> learners) {
        return streamOf(learners)
                .collect(Collectors.groupingBy(
                        Learner::getGroup,
                        TreeMap::new,
                        Collectors.counting()));
    }

    /**
     * Query 4 (summarizingDouble): computes count, sum, min, average, and max of average scores.
     *
     * @param learners source collection of polymorphic learners
     * @return summary statistics of learner average scores
     */
    public static DoubleSummaryStatistics summarizeAverage(List<? extends Learner> learners) {
        return streamOf(learners)
                .collect(Collectors.summarizingDouble(Learner::getAverage));
    }

    /**
     * Query 5 (sorted + limit): returns up to {@code limit} top learners ordered by
     * average score descending and full name ascending.
     *
     * @param learners source collection of polymorphic learners
     * @param limit    maximum number of elements to return (must be {@code >= 0})
     * @return unmodifiable list of top learners
     * @throws IllegalArgumentException if {@code limit < 0}
     */
    public static List<Learner> topByAverage(List<? extends Learner> learners, int limit) {
        Objects.requireNonNull(learners, "learners must not be null");
        if (limit < 0) {
            throw new IllegalArgumentException("Ліміт top-N не може бути від'ємним");
        }
        if (limit == 0) {
            return List.of();
        }
        return learners.stream()
                .sorted(BY_AVERAGE_DESC_THEN_NAME)
                .limit(limit)
                .map(learner -> (Learner) learner)
                .toList();
    }

    /**
     * Query 5 convenience method returning the top {@value #DEFAULT_TOP_LIMIT} learners.
     *
     * @param learners source collection of polymorphic learners
     * @return unmodifiable list of up to 5 top learners
     */
    public static List<Learner> top5ByAverage(List<? extends Learner> learners) {
        return topByAverage(learners, DEFAULT_TOP_LIMIT);
    }

    /**
     * Optional search: finds the first learner matching {@code fullName} in encounter order.
     *
     * @param learners source collection of polymorphic learners
     * @param fullName exact full name to search for
     * @return {@link Optional} containing the first match, or {@link Optional#empty()} if absent
     */
    public static Optional<Learner> findByName(
            List<? extends Learner> learners,
            String fullName) {
        Objects.requireNonNull(learners, "learners must not be null");
        Objects.requireNonNull(fullName, "fullName must not be null");
        return learners.stream()
                .filter(learner -> learner.getName().equals(fullName))
                .map(learner -> (Learner) learner)
                .findFirst();
    }

    private static Stream<? extends Learner> streamOf(List<? extends Learner> learners) {
        return Objects.requireNonNull(learners, "learners must not be null").stream();
    }
}