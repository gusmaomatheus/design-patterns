package patterns.singleton;

public final class MyLog {
    private volatile static MyLog instance;
    private Level logLevel = Level.INFO;

    private MyLog() {
        System.out.println("[MY LOG] Inicializando...");
    }

    public static MyLog getInstance() {
        MyLog copyInstance = instance;

        if (copyInstance != null)
            return instance;

        synchronized (MyLog.class) {
            if (instance == null)
                instance = new MyLog();

            return instance;
        }
    }

    public void setPriority(Level level) {
        this.logLevel = level;
    }

    public void log(String message, Level level) {
        if (!logLevel.isBiggerThan(level)) {
            System.out.printf("[%s] %s%n", level, message);
        }
    }
}
