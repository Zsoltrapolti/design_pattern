package specification;

import model.Task;


public class LongTaskSpecification implements Specification<Task> {
    private static final int LONG_TASK_THRESHOLD = 60;

    @Override
    public boolean isSatisfiedBy(Task task) {
        return task.getEstimatedTime() > LONG_TASK_THRESHOLD;
    }
}