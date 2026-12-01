package ua.lpnu.kzp;

/**
 * Represents a graduate (Master's degree, courses 5+) learner with research bonus (Variant 6).
 */
public final class Master extends Learner {

    private static final int MIN_MASTER_COURSE = 5;
    private static final double DEFAULT_RESEARCH_BONUS = 5.0;

    private final double researchBonus;

    /**
     * Creates a validated Master learner record with the default research bonus.
     *
     * @param name        learner full name
     * @param group       academic group code
     * @param course      study course (5 or higher)
     * @param average     grade point average
     * @param scholarship whether the learner receives a scholarship
     */
    public Master(
            String name,
            String group,
            int course,
            double average,
            boolean scholarship) {
        this(name, group, course, average, scholarship, DEFAULT_RESEARCH_BONUS);
    }

    /**
     * Creates a validated Master learner record with a custom research bonus.
     *
     * @param name          learner full name
     * @param group         academic group code
     * @param course        study course (5 or higher)
     * @param average       grade point average
     * @param scholarship   whether the learner receives a scholarship
     * @param researchBonus additional rating bonus for research work (non-negative finite)
     */
    public Master(
            String name,
            String group,
            int course,
            double average,
            boolean scholarship,
            double researchBonus) {
        super(name, group, course, average, scholarship);
        if (course < MIN_MASTER_COURSE) {
            throw new IllegalArgumentException(
                    "курс магістра має бути не меншим за 5");
        }
        if (Double.isNaN(researchBonus) || Double.isInfinite(researchBonus) || researchBonus < 0.0) {
            throw new IllegalArgumentException(
                    "бонус за наукову роботу не може бути від'ємним");
        }
        this.researchBonus = researchBonus;
    }

    /**
     * Returns the research bonus points awarded to this Master learner.
     *
     * @return non-negative research bonus
     */
    public double getResearchBonus() {
        return researchBonus;
    }

    /**
     * Computes the graduate academic rating including the research bonus
     * and {@link StudyStatus} multiplier.
     *
     * @return calculated master rating
     */
    @Override
    public double calculateRating() {
        return (getAverage() * 1.05 + researchBonus) * getStatus().ratingMultiplier();
    }
}
