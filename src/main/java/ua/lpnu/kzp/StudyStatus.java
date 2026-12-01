package ua.lpnu.kzp;

/**
 * Represents the academic scholarship status and rating multiplier of a learner (Variant 6).
 */
public enum StudyStatus {

    SCHOLARSHIP("стипендіат", 1.10),
    REGULAR("без стипендії", 1.00);

    private final String label;
    private final double ratingMultiplier;

    StudyStatus(String label, double ratingMultiplier) {
        this.label = label;
        this.ratingMultiplier = ratingMultiplier;
    }

    /**
     * Returns the localized human-readable label for reports.
     *
     * @return status label
     */
    public String label() {
        return label;
    }

    /**
     * Returns the rating multiplier associated with this study status.
     *
     * @return rating coefficient
     */
    public double ratingMultiplier() {
        return ratingMultiplier;
    }

    /**
     * Resolves a {@link StudyStatus} from the boolean scholarship flag.
     *
     * @param scholarship {@code true} if the learner receives a scholarship
     * @return corresponding {@link StudyStatus}
     */
    public static StudyStatus fromScholarship(boolean scholarship) {
        return scholarship ? SCHOLARSHIP : REGULAR;
    }
}