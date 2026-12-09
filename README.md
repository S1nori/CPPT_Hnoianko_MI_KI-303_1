# Реєстр студентів (Варіант № 6)

Консольний Java-застосунок для зчитування, валідації та декларативного потокового аналізу записів реєстру студентів за допомогою **Stream API**, ієрархії спадкування `Learner` (`Bachelor`, `Master`) та перелічуваного типу `StudyStatus`.

## Архітектура та компоненти моделі
* **`StudyStatus`** (`ua.lpnu.kzp.StudyStatus`) — `enum` статусу навчання (`SCHOLARSHIP`, `REGULAR`) із текстовим поданням `label()` та коефіцієнтом рейтингу `ratingMultiplier()`.
* **`Learner`** (`ua.lpnu.kzp.Learner`) — базовий абстрактний клас із перевіркою інваріантів у конструкторі (`name`, `group`, `course`, `average`, `scholarship`, `status`), фабрикою `Learner.fromCsv(String)`, узгодженими `equals`/`hashCode` та поліморфним методом `calculateRating()`.
* **`Bachelor` / `Master` / `Student`** — підтипи `Learner` для бакалаврату (1–4 курси), магістратури (5+ курси з бонусом за наукову роботу `researchBonus`) та зворотної сумісності.
* **`StudentQueryService`** (`ua.lpnu.kzp.StudentQueryService`) — набір чистих потокових запитів Stream API для варіанта № 6 без побічних ефектів і розгалужень за типом:
  * `findHonorLearners` / `filterByMinAverage` (`filter`) — відбір студентів із середнім балом не нижче порогу `90.0`;
  * `mapToNames` (`map`) — перетворення колекції у список ПІБ;
  * `countByGroup` (`Collectors.groupingBy` + `TreeMap` + `counting`) — підрахунок кількості студентів за академічною групою;
  * `summarizeAverage` (`Collectors.summarizingDouble`) — зведена статистика середнього балу (`count`, `sum`, `min`, `average`, `max`);
  * `top5ByAverage` / `topByAverage` (`sorted` + складений компаратор `BY_AVERAGE_DESC_THEN_NAME` + `limit`) — вибір перших `N` записів за балом за спаданням і ПІБ за зростанням;
  * `findByName` (`filter` + `findFirst`) — безпечний пошук за ПІБ із поверненням `Optional<Learner>`.
* **`StudentReportService`** — обчислює підсумкові метрики реєстру через конвеєри Stream API (`summarizingDouble`, `filter().count()`) та формує текстовий звіт.

## Формат вхідних даних (`data/input.csv`)
Кодування: `UTF-8`, роздільник полів: `;`, порядок полів:
`name;group;course;average;scholarship`

Приклад:
```text
Іван Петренко;КІ-301;3;87.5;true
Марія Коваль;КІ-502;5;92.0;false
```

## Збірка, перевірка та запуск
```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
.\mvnw.cmd package
java -jar target/lab01-1.3.0.jar --version
java -jar target/lab01-1.3.0.jar --input data/input.csv --output out/report.txt
```
На macOS та Ubuntu замість `.\mvnw.cmd` використовуйте `./mvnw`.