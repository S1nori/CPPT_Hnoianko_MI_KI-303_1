package ua.lpnu.kzp;

/**
 * Represents an undergraduate (Bachelor's degree, courses 1–4) learner (Variant 6).
 */
public final class Bachelor extends Learner {

    private static final int MAX_BACHELOR_COURSE = 4;

    /**
     * Creates a validated Bachelor learner record.
     *
     * @param name        learner full name
     * @param group       academic group code
     * @param course      study course (1..4)
     * @param average     grade point average
     * @param scholarship whether the learner receives a scholarship
     */
    public Bachelor(
            String name,
            String group,
            int course,
            double average,
            boolean scholarship) {
        super(name, group, course, average, scholarship);
        if (course > MAX_BACHELOR_COURSE) {
            throw new IllegalArgumentException(
                    "курс бакалавра має бути в межах від 1 до 4");
        }
    }

    /**
     * Computes the undergraduate academic rating taking course progression
     * and {@link StudyStatus} multiplier into account.
     *
     * @return calculated bachelor rating
     */
    @Override
    public double calculateRating() {
        double courseFactor = 1.0 + 0.02 * (getCourse() - 1);
        return getAverage() * courseFactor * getStatus().ratingMultiplier();
    }
}
