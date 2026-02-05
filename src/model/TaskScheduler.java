package model;

import strategy.StudyStrategy;


public class TaskScheduler {
    private StudyStrategy strategy;

    public TaskScheduler(StudyStrategy strategy) {
        this.strategy = strategy;
    }


    public String getScheduleInfo() {
        return String.format("Stratégia: %s | Szünet: %d perc | %s",
                strategy.getStrategyName(),
                strategy.getBreakTime(),
                strategy.getSessionDescription());
    }
}