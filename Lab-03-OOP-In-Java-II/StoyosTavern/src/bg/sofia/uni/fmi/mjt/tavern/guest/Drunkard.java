package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Drunkard extends Guest {
    public Drunkard(String name) {
        super(name);
    }

    @Override
    public int getTipsyThreshold() {
        return 2;
    }

    @Override
    public Mood reactToInsult(Mood mood) {
        return mood.escalate();
    }

    @Override
    public Mood reactToCheat(Mood mood) {
        return mood;
    }

    @Override
    public Mood intervene(Mood mood) {
        return mood;
    }
}