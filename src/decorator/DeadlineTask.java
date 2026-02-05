package decorator;

import model.Task;


public class DeadlineTask extends TaskDecorator {

    public DeadlineTask(Task task) {
        super(task);
    }

    @Override
    public String getDescription() {
        return "[HATÁRIDŐS] " + wrappedTask.getDescription();
    }

    @Override
    public int getEstimatedTime() {
        // Deadline tasks might need buffer time
        return (int) (wrappedTask.getEstimatedTime() * 1.1);
    }
}