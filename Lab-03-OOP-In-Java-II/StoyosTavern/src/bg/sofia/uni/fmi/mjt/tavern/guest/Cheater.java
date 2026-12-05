package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Cheater extends Guest {
    public Cheater(String name) {
        super(name);
    }

    @Override
    public int getTipsyThreshold() {
        return 3;
    }

    @Override
    public Mood reactToInsult(Mood mood) {
        return mood.escalate();
    }

    @Override
    public Mood reactToCheat(Mood mood) {
        return mood.calmDown();
    }

    @Override
    public Mood intervene(Mood mood) {
        return mood;
    }
}