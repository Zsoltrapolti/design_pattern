package strategy;


public class RelaxedStrategy implements StudyStrategy {

    @Override
    public int calculateStudyTime(int baseDuration) {
        // Relaxed: shorter sessions
        return (int) (baseDuration * 0.8);
    }

    @Override
    public int getBreakTime() {
        // Longer breaks for relaxed study
        return 15;
    }

    @Override
    public String getStrategyName() {
        return "Laza";
    }

    @Override
    public String getSessionDescription() {
        return "Nyugodt tanulás rövidebb blokkokban, hosszabb szünetekkel.";
    }
}