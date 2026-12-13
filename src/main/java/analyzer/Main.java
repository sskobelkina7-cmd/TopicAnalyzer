package analyzer;

import javafx.application.Application;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Точка входа в программу.
 * Если при запуске указан путь к файлу - работает в консоли,
 * иначе открывает графический интерфейс.
 */
public class Main {

    private static final Logger log = LogManager.getLogger(Main.class);

    /**
     * Запуск программы.
     *
     * @param args путь к файлу (необязательно)
     */
    public static void main(String[] args) {
        log.info("Программа запущена");
        int status = 0;
        try {
            if (args.length > 0) {
                status = ConsoleApp.run(args[0]);
            } else {
                Application.launch(GuiApp.class, args);
            }
        } catch (Exception e) {
            status = 2;
            log.error("Непредвиденная ошибка", e);
            System.out.println("Непредвиденная ошибка: " + e.getMessage());
        }
        log.info("Программа завершена");
        if (status != 0) {
            System.exit(status);
        }
    }
}
