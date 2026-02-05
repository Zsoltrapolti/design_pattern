package strategy;


public class IntensiveStrategy implements StudyStrategy {

    @Override
    public int calculateStudyTime(int baseDuration) {
        // Intensive: longer focused sessions
        return (int) (baseDuration * 1.3);
    }

    @Override
    public int getBreakTime() {
        return 5;
    }

    @Override
    public String getStrategyName() {
        return "Intenzív";
    }

    @Override
    public String getSessionDescription() {
        return "Koncentrált tanulás hosszabb blokkokban, rövid szünetekkel.";
    }
}