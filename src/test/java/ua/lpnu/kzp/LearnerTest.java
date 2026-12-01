package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import ua.lpnu.kzp.StudentReportService.StudentMetrics;

class LearnerTest {

    @Test
    void fromCsvCreatesBachelorAndMasterSubtypesByCourse() {
        Learner bachelor = Learner.fromCsv("Іван Петренко;КІ-301;3;87.5;true");
        Learner master = Learner.fromCsv("Марія Коваль;КІ-302;5;92.0;false");

        assertInstanceOf(Bachelor.class, bachelor);
        assertInstanceOf(Master.class, master);
        assertEquals(StudyStatus.SCHOLARSHIP, bachelor.getStatus());
        assertEquals(StudyStatus.REGULAR, master.getStatus());
    }

    @Test
    void subtypesRejectInvalidCourseAndResearchBonus() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bachelor("Іван Петренко", "КІ-301", 5, 85.0, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Master("Марія Коваль", "КІ-302", 4, 85.0, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Master("Марія Коваль", "КІ-302", 5, 85.0, false, -1.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Bachelor("", "КІ-301", 2, 85.0, false));
    }

    @Test
    void polymorphicCalculateRatingDiffersAcrossSubtypes() {
        Learner bachelor = new Bachelor("Олег Шевченко", "КІ-301", 3, 80.0, true);
        Learner master = new Master("Олег Шевченко", "КІ-301", 5, 80.0, true);

        assertNotEquals(bachelor.calculateRating(), master.calculateRating(), 0.0001);
        assertEquals(91.52, bachelor.calculateRating(), 0.0001);
        assertEquals(97.90, master.calculateRating(), 0.0001);
    }

    @Test
    void reportServiceComputesMetricsPolymorphically() {
        List<Learner> learners = List.of(
                new Bachelor("Іван Петренко", "КІ-301", 3, 80.0, true),
                new Master("Марія Коваль", "КІ-302", 5, 90.0, false));

        StudentMetrics metrics = StudentReportService.calculate(learners);

        assertEquals(2, metrics.validCount());
        assertEquals(85.00, metrics.averageScore(), 0.0001);
        assertEquals(95.51, metrics.averageRating(), 0.0001);
        assertEquals(99.50, metrics.maxRating(), 0.0001);
    }

    @Test
    void equalsAndHashCodePreventDuplicatesInHashSetAndDistinguishSubtypes() {
        Learner first = new Bachelor("Іван Петренко", "КІ-301", 3, 87.5, true);
        Learner duplicate = new Bachelor("Іван Петренко", "КІ-301", 3, 87.5, true);
        Learner master = new Master("Іван Петренко", "КІ-301", 5, 87.5, true);

        assertEquals(first, duplicate);
        assertEquals(first.hashCode(), duplicate.hashCode());
        assertNotEquals(first, master);

        Set<Learner> unique = new HashSet<>();
        unique.add(first);
        unique.add(duplicate);
        unique.add(master);

        assertEquals(2, unique.size());
    }

    @Test
    void studyStatusEnumProvidesLabelsAndMultipliers() {
        assertEquals("стипендіат", StudyStatus.SCHOLARSHIP.label());
        assertEquals(1.10, StudyStatus.SCHOLARSHIP.ratingMultiplier(), 0.0001);
        assertTrue(StudyStatus.REGULAR.ratingMultiplier() < StudyStatus.SCHOLARSHIP.ratingMultiplier());
    }
}
