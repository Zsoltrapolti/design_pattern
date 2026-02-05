package model;


public class StudyTask {
    private final String topic;
    private final int durationMinutes;
    private final int priority;
    private final String notes;

    private StudyTask(Builder builder) {
        this.topic = builder.topic;
        this.durationMinutes = builder.durationMinutes;
        this.priority = builder.priority;
        this.notes = builder.notes;
    }

    public String getTopic() {
        return topic;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }




    public static class Builder {
        private final String topic;
        private int durationMinutes = 30;
        private int priority = 3;
        private String notes = "";

        public Builder(String topic) {
            if (topic == null || topic.trim().isEmpty()) {
                throw new IllegalArgumentException("A téma nem lehet üres!");
            }
            this.topic = topic;
        }

        public Builder duration(int durationMinutes) {
            if (durationMinutes <= 0) {
                throw new IllegalArgumentException("Az időtartam pozitív kell legyen!");
            }
            this.durationMinutes = durationMinutes;
            return this;
        }

        public Builder priority(int priority) {
            if (priority < 1 || priority > 5) {
                throw new IllegalArgumentException("A prioritás 1 és 5 között kell legyen!");
            }
            this.priority = priority;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes != null ? notes : "";
            return this;
        }

        public StudyTask build() {
            return new StudyTask(this);
        }
    }

    @Override
    public String toString() {
        return String.format("StudyTask[topic=%s, duration=%d, priority=%d]",
                topic, durationMinutes, priority);
    }
}