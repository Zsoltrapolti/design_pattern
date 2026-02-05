package decorator;

import model.Task;


public class BasicTask implements Task {
    private final String topic;
    private final int duration;

    public BasicTask(String topic, int duration) {
        this.topic = topic;
        this.duration = duration;
    }

    @Override
    public String getDescription() {
        return topic;
    }

    @Override
    public int getEstimatedTime() {
        return duration;
    }
}