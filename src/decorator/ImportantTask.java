package decorator;

import model.Task;


public class ImportantTask extends TaskDecorator {

    public ImportantTask(Task task) {
        super(task);
    }

    @Override
    public String getDescription() {
        return "[FONTOS] " + wrappedTask.getDescription();
    }

    @Override
    public int getEstimatedTime() {
        // Important tasks might need extra focus time
        return (int) (wrappedTask.getEstimatedTime() * 1.15);
    }
}