package bg.sofia.uni.fmi.mjt.tavern.guest;

public enum Mood {
    CALM,
    TENSE,
    ANGRY,
    BRAWLING;

    public Mood escalate() {
        return switch (this) {
            case CALM -> TENSE;
            case TENSE -> ANGRY;
            case ANGRY, BRAWLING -> BRAWLING;
            default -> this;
        };
    }

    public Mood calmDown() {
        return switch (this) {
            case BRAWLING -> ANGRY;
            case ANGRY -> TENSE;
            case TENSE, CALM -> CALM;
            default -> this;
        };
    }
}