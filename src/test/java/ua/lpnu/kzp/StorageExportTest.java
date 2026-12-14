package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StorageExportTest {

    @TempDir
    Path tempDir;

    /** Auxiliary unrelated class proving CsvExporter is completely domain-agnostic. */
    static final class BookItem {

        @CsvColumn("Автор")
        private final String author;

        @CsvColumn("Назва")
        private final String title;

        BookItem(String author, String title) {
            this.author = author;
            this.title = title;
        }
    }

    /** Auxiliary class without any @CsvColumn annotations. */
    static final class UnannotatedItem {
        private final String value = "test";

        String value() {
            return value;
        }
    }

    @Test
    void repositoryStoresItemsReturnsUnmodifiableSnapshotAndFindsByPredicate() {
        Repository<LearnerRecord> repository = new Repository<>();
        LearnerRecord first = new LearnerRecord("Іван Петренко", "КІ-301", 3, 87.5);
        LearnerRecord second = new LearnerRecord("Марія Коваль", "КІ-502", 5, 92.0);
        repository.add(first);
        repository.add(second);

        List<LearnerRecord> snapshot = repository.all();
        assertEquals(2, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(first));
        assertThrows(NullPointerException.class, () -> repository.add(null));

        List<LearnerRecord> honors = repository.find(record -> record.average() >= 90.0);
        assertEquals(List.of(second), honors);
    }

    @Test
    void exporterWritesDeterministicHeaderAndPerformsFullRoundTrip() throws Exception {
        Repository<LearnerRecord> repository = new Repository<>();
        repository.add(new LearnerRecord("Іван Петренко", "КІ-301", 3, 87.5));
        repository.add(new LearnerRecord("Марія Коваль", "КІ-502", 5, 92.0));
        repository.add(new LearnerRecord("Богдан Ткаченко", "КІ-301", 3, 90.0));
        repository.add(new LearnerRecord("Софія Савченко", "КІ-502", 5, 90.0));
        repository.add(new LearnerRecord("Анастасія Бондар", "КІ-506", 5, 82.0));
        repository.add(new LearnerRecord("Олег Шевченко", "КІ-201", 2, 65.5));

        Path csvFile = tempDir.resolve("students.csv");
        CsvExporter.write(csvFile, LearnerRecord.class, repository.all());

        String csvContent = Files.readString(csvFile, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(csvContent);

        assertEquals(7, rows.size());
        assertEquals("середній бал,ПІБ,група,курс", String.join(",", rows.get(0)));

        List<LearnerRecord> restored = Main.readRecordsFromCsv(csvFile);
        assertEquals(repository.all(), restored);
        assertEquals(
                repository.all().stream().map(LearnerRecord::roundTripKey).toList(),
                restored.stream().map(LearnerRecord::roundTripKey).toList());
    }

    @Test
    void exporterAndParserPreserveCommasQuotesAndMultilineFields() throws Exception {
        List<LearnerRecord> original = List.of(
                new LearnerRecord("Петренко, Іван \"Маестро\"", "КІ-301", 3, 88.5),
                new LearnerRecord("Коваль Марія\n(староста групи)", "КІ-502", 5, 94.0));

        Path csvFile = tempDir.resolve("escaped-students.csv");
        CsvExporter.write(csvFile, LearnerRecord.class, original);

        String csvContent = Files.readString(csvFile, StandardCharsets.UTF_8);
        assertTrue(csvContent.contains("\"Петренко, Іван \"\"Маестро\"\"\""));
        assertTrue(csvContent.contains("\"Коваль Марія\n(староста групи)\""));

        List<List<String>> logicalRows = CsvParser.parseDocument(csvContent);
        assertEquals(3, logicalRows.size());

        List<LearnerRecord> restored = Main.readRecordsFromCsv(csvFile);
        assertEquals(original, restored);
    }

    @Test
    void exporterSupportsAnyArbitraryAnnotatedClassWithoutDomainCoupling() throws Exception {
        Path booksCsv = tempDir.resolve("books.csv");
        CsvExporter.write(
                booksCsv,
                BookItem.class,
                List.of(new BookItem("Іван Франко", "Захар Беркут, повість")));

        String content = Files.readString(booksCsv, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(content);
        assertEquals(List.of("Автор", "Назва"), rows.get(0));
        assertEquals(List.of("Іван Франко", "Захар Беркут, повість"), rows.get(1));
    }

    @Test
    void handlesEmptyExportAndRejectsMalformedCsvOrUnannotatedClass() throws Exception {
        Path emptyCsv = tempDir.resolve("empty.csv");
        CsvExporter.write(emptyCsv, LearnerRecord.class, List.of());

        String content = Files.readString(emptyCsv, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(content);
        assertEquals(1, rows.size());
        assertEquals(List.of("середній бал", "ПІБ", "група", "курс"), rows.get(0));
        assertEquals(List.of(), Main.readRecordsFromCsv(emptyCsv));

        assertThrows(
                DataStorageException.class,
                () -> LearnerRecord.fromCsv("87.5,Іван Петренко,КІ-301"));

        DataStorageException numberError = assertThrows(
                DataStorageException.class,
                () -> LearnerRecord.fromCsv("не_число,Іван Петренко,КІ-301,3"));
        assertInstanceOf(NumberFormatException.class, numberError.getCause());

        assertThrows(
                DataStorageException.class,
                () -> CsvParser.parseDocument("\"Незакриті лапки,КІ-301"));

        Path unannotatedCsv = tempDir.resolve("none.csv");
        assertThrows(
                DataStorageException.class,
                () -> CsvExporter.write(unannotatedCsv, UnannotatedItem.class, List.of()));
    }

    @Test
    void wrapsFileSystemIoExceptionWithCause() throws Exception {
        Path directoryInsteadOfFile = tempDir.resolve("as-directory");
        Files.createDirectory(directoryInsteadOfFile);

        DataStorageException exception = assertThrows(
                DataStorageException.class,
                () -> CsvExporter.write(directoryInsteadOfFile, LearnerRecord.class, List.of()));
        assertInstanceOf(IOException.class, exception.getCause());
    }
}