package strategy;


public class StudyAdvisor {
    private StudyStrategy strategy;

    public StudyAdvisor(StudyStrategy strategy) {
        this.strategy = strategy;
    }



    public int planStudyTime(int baseDuration) {
        return strategy.calculateStudyTime(baseDuration);
    }

    public int recommendBreak() {
        return strategy.getBreakTime();
    }


}