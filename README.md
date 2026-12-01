# Реєстр студентів (Варіант № 6)

Консольний Java-застосунок для зчитування, валідації та поліморфного статистичного аналізу записів реєстру студентів із використанням ієрархії спадкування `Learner` (`Bachelor`, `Master`), перелічуваного типу `StudyStatus` та допоміжного незмінного типу `GradeScholarship`.

## Ієрархія та структура предметної моделі
* **`StudyStatus`** (`ua.lpnu.kzp.StudyStatus`) — `enum` статусу навчання (`SCHOLARSHIP`, `REGULAR`) із текстовим поданням `label()` та коефіцієнтом рейтингу `ratingMultiplier()`.
* **`Learner`** (`ua.lpnu.kzp.Learner`) — базовий абстрактний клас із перевіркою спільних інваріантів у конструкторі (`name`, `group`, `course`, `average`, `scholarship`, `status`), фабричним методом `Learner.fromCsv(String)`, узгодженими `equals`/`hashCode` та абстрактним поліморфним методом `calculateRating()`.
* **`Bachelor`** (`ua.lpnu.kzp.Bachelor`) — фінальний підтип `Learner` для студентів бакалаврату (1–4 курси) із власною формулою розрахунку рейтингу `calculateRating()`.
* **`Master`** (`ua.lpnu.kzp.Master`) — фінальний підтип `Learner` для магістрантів (5+ курси) із додатковим полем `researchBonus` та власною реалізацією `calculateRating()`.
* **`Student`** (`ua.lpnu.kzp.Student`) — підтип `Learner` для зворотної сумісності з моделлю лабораторної роботи № 2.
* **`GradeScholarship`** (`ua.lpnu.kzp.GradeScholarship`) — незмінний `record(double average, boolean scholarship)` для агрегації середнього балу та ознаки стипендії.
* **`DataValidator`** — розбирає вхідні рядки у поліморфний список `List<Learner>` та фіксує помилки валідації з номерами рядків.
* **`StudentReportService`** — поліморфно обчислює показники реєстру за `List<? extends Learner>` без розгалужень за типом об'єкта і формує звіт.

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
java -jar target/lab01-1.2.0.jar --version
java -jar target/lab01-1.2.0.jar --input data/input.csv --output out/report.txt
```
На macOS та Ubuntu замість `.\mvnw.cmd` використовуйте `./mvnw`.