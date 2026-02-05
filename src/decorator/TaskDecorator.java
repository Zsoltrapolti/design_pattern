package decorator;

import model.Task;


public abstract class TaskDecorator implements Task {
    protected Task wrappedTask;

    public TaskDecorator(Task task) {
        this.wrappedTask = task;
    }

    @Override
    public String getDescription() {
        return wrappedTask.getDescription();
    }

    @Override
    public int getEstimatedTime() {
        return wrappedTask.getEstimatedTime();
    }
}