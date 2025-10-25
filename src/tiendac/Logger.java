package tiendac;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public interface Logger {
    void info(String m);
    void warn(String m);
    void error(String m);
}

class AppLogger implements Logger {
    private static volatile AppLogger instance;
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AppLogger() {}

    public static AppLogger getInstance() {
        if (instance == null) synchronized (AppLogger.class) {
            if (instance == null) instance = new AppLogger();
        }
        return instance;
    }

    public void info(String m){ System.out.println("[INFO  "+LocalDateTime.now().format(fmt)+"] "+m); }
    public void warn(String m){ System.out.println("[WARN  "+LocalDateTime.now().format(fmt)+"] "+m); }
    public void error(String m){ System.out.println("[ERROR "+LocalDateTime.now().format(fmt)+"] "+m); }
}
