package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Hothead extends Guest {
    public Hothead(String name) {
        super(name);
    }

    @Override
    public int getTipsyThreshold() {
        return 4;
    }

    @Override
    public Mood reactToInsult(Mood mood) {
        return Mood.BRAWLING;
    }

    @Override
    public Mood reactToCheat(Mood mood) {
        return mood.escalate().escalate();
    }

    @Override
    public Mood intervene(Mood mood) {
        return mood.escalate();
    }
}