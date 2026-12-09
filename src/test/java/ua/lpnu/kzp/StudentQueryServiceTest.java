package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import ua.lpnu.kzp.StudentReportService.StudentMetrics;

class StudentQueryServiceTest {

    private final List<Learner> sampleLearners = List.of(
            new Bachelor("Іван Петренко", "КІ-301", 3, 87.5, true),
            new Master("Марія Коваль", "КІ-502", 5, 92.0, false),
            new Bachelor("Богдан Ткаченко", "КІ-301", 3, 90.0, false),
            new Master("Софія Савченко", "КІ-502", 5, 90.0, false),
            new Master("Анастасія Бондар", "КІ-506", 5, 82.0, false),
            new Bachelor("Олег Шевченко", "КІ-201", 2, 65.5, true));

    @Test
    void filterIncludesBoundary90AndExcludesBelowThreshold() {
        List<Learner> honors = StudentQueryService.findHonorLearners(sampleLearners);

        assertEquals(
                List.of("Марія Коваль", "Богдан Ткаченко", "Софія Савченко"),
                honors.stream().map(Learner::getName).toList());
    }

    @Test
    void mapExtractsFullNamesInEncounterOrder() {
        List<String> names = StudentQueryService.mapToNames(sampleLearners);

        assertEquals(
                List.of(
                        "Іван Петренко",
                        "Марія Коваль",
                        "Богдан Ткаченко",
                        "Софія Савченко",
                        "Анастасія Бондар",
                        "Олег Шевченко"),
                names);
    }

    @Test
    void groupingCountsLearnersByGroupWithDeterministicKeys() {
        Map<String, Long> grouped = StudentQueryService.countByGroup(sampleLearners);

        assertEquals(
                Map.of("КІ-201", 1L, "КІ-301", 2L, "КІ-502", 2L, "КІ-506", 1L),
                grouped);
        assertEquals(
                List.of("КІ-201", "КІ-301", "КІ-502", "КІ-506"),
                new ArrayList<>(grouped.keySet()));
    }

    @Test
    void summarizingComputesAccurateAverageStatistics() {
        DoubleSummaryStatistics stats = StudentQueryService.summarizeAverage(sampleLearners);

        assertEquals(6, stats.getCount());
        assertEquals(507.00, stats.getSum(), 0.0001);
        assertEquals(65.50, stats.getMin(), 0.0001);
        assertEquals(84.50, stats.getAverage(), 0.0001);
        assertEquals(92.00, stats.getMax(), 0.0001);
    }

    @Test
    void top5OrdersByAverageDescendingThenNameAscendingAndTruncatesSixth() {
        List<Learner> top5 = StudentQueryService.top5ByAverage(sampleLearners);

        assertEquals(5, top5.size());
        assertEquals(
                List.of(
                        "Марія Коваль",
                        "Богдан Ткаченко",
                        "Софія Савченко",
                        "Іван Петренко",
                        "Анастасія Бондар"),
                top5.stream().map(Learner::getName).toList());
    }

    @Test
    void topHandlesZeroOversizedAndNegativeLimits() {
        assertEquals(List.of(), StudentQueryService.topByAverage(sampleLearners, 0));
        assertEquals(6, StudentQueryService.topByAverage(sampleLearners, 20).size());
        assertThrows(
                IllegalArgumentException.class,
                () -> StudentQueryService.topByAverage(sampleLearners, -1));
    }

    @Test
    void findByNameReturnsFirstMatchEmptyWhenMissingAndPreservesFirstDuplicate() {
        Optional<Learner> found = StudentQueryService.findByName(sampleLearners, "Марія Коваль");
        Optional<Learner> missing = StudentQueryService.findByName(sampleLearners, "Невідомий Студент");

        assertTrue(found.isPresent());
        assertEquals("КІ-502", found.get().getGroup());
        assertTrue(missing.isEmpty());

        List<Learner> withDuplicateNames = List.of(
                new Bachelor("Іван Петренко", "КІ-301", 3, 87.5, true),
                new Master("Іван Петренко", "КІ-502", 5, 95.0, false));
        Optional<Learner> firstDuplicate =
                StudentQueryService.findByName(withDuplicateNames, "Іван Петренко");
        assertTrue(firstDuplicate.isPresent());
        assertEquals("КІ-301", firstDuplicate.get().getGroup());
    }

    @Test
    void queriesHandleEmptyInputAndDoNotMutateSourceList() {
        List<Learner> empty = List.of();
        assertEquals(List.of(), StudentQueryService.findHonorLearners(empty));
        assertEquals(List.of(), StudentQueryService.mapToNames(empty));
        assertEquals(Map.of(), StudentQueryService.countByGroup(empty));
        assertEquals(0, StudentQueryService.summarizeAverage(empty).getCount());
        assertEquals(List.of(), StudentQueryService.top5ByAverage(empty));
        assertTrue(StudentQueryService.findByName(empty, "Іван Петренко").isEmpty());

        List<Learner> mutableInput = new ArrayList<>(sampleLearners);
        List<Learner> snapshot = List.copyOf(mutableInput);

        StudentQueryService.findHonorLearners(mutableInput);
        StudentQueryService.mapToNames(mutableInput);
        StudentQueryService.countByGroup(mutableInput);
        StudentQueryService.summarizeAverage(mutableInput);
        StudentQueryService.top5ByAverage(mutableInput);
        StudentQueryService.findByName(mutableInput, "Марія Коваль");

        assertEquals(snapshot, mutableInput);
    }

    @Test
    void streamImplementationsMatchLegacyImperativeLoops() {
        List<String> legacyHonorNames = new ArrayList<>();
        Map<String, Long> legacyGroupCounts = new HashMap<>();
        double legacySum = 0.0;
        double legacyMax = Double.NEGATIVE_INFINITY;
        int legacyScholarships = 0;

        for (Learner learner : sampleLearners) {
            if (learner.getAverage() >= 90.0) {
                legacyHonorNames.add(learner.getName());
            }
            legacyGroupCounts.merge(learner.getGroup(), 1L, Long::sum);
            legacySum += learner.getAverage();
            legacyMax = Math.max(legacyMax, learner.getAverage());
            if (learner.isScholarship()) {
                legacyScholarships++;
            }
        }

        assertEquals(
                legacyHonorNames,
                StudentQueryService.findHonorLearners(sampleLearners).stream()
                        .map(Learner::getName)
                        .toList());
        assertEquals(legacyGroupCounts, StudentQueryService.countByGroup(sampleLearners));

        StudentMetrics streamMetrics = StudentReportService.calculate(sampleLearners);
        assertEquals(sampleLearners.size(), streamMetrics.validCount());
        assertEquals(legacySum / sampleLearners.size(), streamMetrics.averageScore(), 0.0001);
        assertEquals(legacyMax, streamMetrics.maxScore(), 0.0001);
        assertEquals(legacyScholarships, streamMetrics.scholarshipCount());
    }
}