package strategy;


public interface StudyStrategy {

    int calculateStudyTime(int baseDuration);

    int getBreakTime();


    String getStrategyName();


    String getSessionDescription();
}