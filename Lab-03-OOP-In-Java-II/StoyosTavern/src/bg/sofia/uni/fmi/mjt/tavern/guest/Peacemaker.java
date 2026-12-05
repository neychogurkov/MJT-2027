package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Peacemaker extends Guest {
    public Peacemaker(String name) {
        super(name);
    }

    @Override
    public int getTipsyThreshold() {
        return 5;
    }

    @Override
    public Mood reactToInsult(Mood mood) {
        return mood;
    }

    @Override
    public Mood reactToCheat(Mood mood) {
        return mood;
    }

    @Override
    public Mood intervene(Mood mood) {
        return mood.calmDown();
    }
}