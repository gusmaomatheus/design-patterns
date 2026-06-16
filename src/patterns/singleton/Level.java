package patterns.singleton;

public enum Level {
    INFO(0),
    WARN(1),
    ERROR(2);

    private final int priority;

    Level(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isBiggerThan(Level another) {
        return this.priority > another.getPriority();
    }
}
