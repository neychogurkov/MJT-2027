package bg.sofia.uni.fmi.mjt.tavern.guest;

public abstract class Guest {
    private final String name;
    private Mood mood;
    private int rakias;
    private int tab;

    public Guest(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException();
        }

        this.name = name;
        reset();
    }

    public String getName() {
        return name;
    }

    public Mood getMood() {
        return mood;
    }

    public void setMood(Mood mood) {
        this.mood = mood;
    }

    public int getRakias() {
        return rakias;
    }

    public int getTab() {
        return tab;
    }

    public void drink(int amount, int price) {
        rakias += amount;
        tab += amount * price;
    }

    public void pay(int amount) {
        tab = Math.max(0, tab - amount);
    }

    public boolean isTipsy() {
        return rakias >= getTipsyThreshold();
    }

    public void reset() {
        mood = Mood.CALM;
        rakias = 0;
        tab = 0;
    }

    public abstract int getTipsyThreshold();

    public abstract Mood reactToInsult(Mood currentMood);

    public abstract Mood reactToCheat(Mood currentMood);

    public abstract Mood intervene(Mood currentMood);
}