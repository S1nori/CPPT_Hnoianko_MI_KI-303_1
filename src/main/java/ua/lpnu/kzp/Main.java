package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import ua.lpnu.kzp.DataValidator.ValidationResult;
import ua.lpnu.kzp.StudentReportService.StudentMetrics;

/**
 * Entry point of the KZP console application (Variant 6: Student Registry).
 */
public final class Main {

    private static final Path DEFAULT_INPUT = Path.of("data", "input.csv");
    private static final Path DEFAULT_OUTPUT = Path.of("out", "report.txt");
    private static final Path DEFAULT_EXPORT = Path.of("out", "students-export.csv");

    private Main() {
    }

    /**
     * Parses CLI arguments, reads input records, computes metrics, outputs the report,
     * stores records in {@link Repository}, and exports UTF-8 CSV with round-trip verification.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        if (args.length == 1 && "--version".equals(args[0])) {
            System.out.printf("%s%n", BuildInfo.version());
            return;
        }

        if (args.length == 1 && "--help".equals(args[0])) {
            printHelp();
            return;
        }

        Path inputPath = DEFAULT_INPUT;
        Path outputPath = DEFAULT_OUTPUT;
        Path exportPath = DEFAULT_EXPORT;
        boolean explicitExport = false;

        int i = 0;
        while (i < args.length) {
            switch (args[i]) {
                case "--help" -> {
                    printHelp();
                    return;
                }
                case "--version" -> {
                    System.out.printf("%s%n", BuildInfo.version());
                    return;
                }
                case "--input" -> {
                    if (i + 1 >= args.length) {
                        System.err.printf("Помилка: після --input потрібно вказати шлях до файла.%n");
                        return;
                    }
                    inputPath = Path.of(args[i + 1]);
                    i += 2;
                }
                case "--output" -> {
                    if (i + 1 >= args.length) {
                        System.err.printf("Помилка: після --output потрібно вказати шлях до файла.%n");
                        return;
                    }
                    outputPath = Path.of(args[i + 1]);
                    i += 2;
                }
                case "--export" -> {
                    if (i + 1 >= args.length) {
                        System.err.printf("Помилка: після --export потрібно вказати шлях до CSV-файла.%n");
                        return;
                    }
                    exportPath = Path.of(args[i + 1]);
                    explicitExport = true;
                    i += 2;
                }
                default -> {
                    System.err.printf("Невідомий аргумент: %s%n", args[i]);
                    printHelp();
                    return;
                }
            }
        }

        try {
            List<String> rawLines = CsvReader.readLines(inputPath);
            ValidationResult validation = DataValidator.validateAll(rawLines);
            StudentMetrics metrics = StudentReportService.calculate(validation.validLearners());
            String report = StudentReportService.formatReport(metrics, validation.errors());

            System.out.printf(Locale.ROOT, "%s", report);
            StudentReportService.writeReport(outputPath, report);
            System.out.printf(Locale.ROOT, "Звіт збережено у файл: %s%n", outputPath);

            Repository<LearnerRecord> repository = new Repository<>();
            for (Learner learner : validation.validLearners()) {
                repository.add(LearnerRecord.fromLearner(learner));
            }

            CsvExporter.write(exportPath, LearnerRecord.class, repository.all());
            List<LearnerRecord> restored = readRecordsFromCsv(exportPath);

            if (!repository.all().equals(restored)) {
                throw new DataStorageException(
                        "Помилка перевірки round-trip: відновлені записи не збігаються з початковими");
            }

            if (explicitExport) {
                System.out.printf(Locale.ROOT, "=== CSV-експорт та перевірка round-trip ===%n");
                System.out.printf(Locale.ROOT, "Файл експорту: %s%n", exportPath);
                System.out.printf(Locale.ROOT, "Записів у сховищі: %d%n", repository.all().size());
                System.out.printf(Locale.ROOT, "Відновлено об'єктів: %d%n", restored.size());
                System.out.printf(Locale.ROOT, "Round-trip перевірка: %s%n", repository.all().equals(restored));
            }
        } catch (IOException exception) {
            System.err.printf(
                    Locale.ROOT,
                    "Помилка вводу-виводу під час обробки файлів: %s%n",
                    exception.getMessage());
        } catch (DataStorageException exception) {
            System.err.printf(
                    Locale.ROOT,
                    "Помилка збереження або експорту CSV: %s%n",
                    exception.getMessage());
        }
    }

    /**
     * Reads and restores {@link LearnerRecord} instances from an exported UTF-8 CSV file.
     *
     * @param csvPath path to exported CSV file
     * @return restored unmodifiable list of {@link LearnerRecord}
     * @throws DataStorageException if reading or parsing fails
     */
    public static List<LearnerRecord> readRecordsFromCsv(Path csvPath) throws DataStorageException {
        try {
            String content = Files.readString(csvPath, StandardCharsets.UTF_8);
            List<List<String>> rows = CsvParser.parseDocument(content);
            if (rows.isEmpty()) {
                return List.of();
            }
            List<LearnerRecord> restored = new ArrayList<>();
            for (int i = 1; i < rows.size(); i++) {
                restored.add(LearnerRecord.fromFields(rows.get(i)));
            }
            return List.copyOf(restored);
        } catch (IOException exception) {
            throw new DataStorageException("Не вдалося прочитати CSV-файл: " + csvPath, exception);
        }
    }

    private static void printHelp() {
        System.out.printf(
                "Використання: java -jar target/lab01-1.4.0.jar [--help] [--version] [--input <файл>] [--output <файл>] [--export <файл>]%n"
                        + "  --help             показати довідку%n"
                        + "  --version          вивести версію програми та номер збірки%n"
                        + "  --input <файл>     шлях до вхідного CSV-файла (за замовчуванням: data/input.csv)%n"
                        + "  --output <файл>    шлях до вихідного файла звіту (за замовчуванням: out/report.txt)%n"
                        + "  --export <файл>    шлях до експортованого UTF-8 CSV (за замовчуванням: out/students-export.csv)%n");
    }
}