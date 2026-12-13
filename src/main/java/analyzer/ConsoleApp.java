package analyzer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Консольный режим: анализ файла, путь к которому передан при запуске.
 */
public class ConsoleApp {

    private static final Logger log = LogManager.getLogger(ConsoleApp.class);

    /**
     * Анализирует файл и выводит результат в консоль.
     *
     * @param path путь к файлу
     */
    public static int run(String path) {
        TopicAnalyzer analyzer = new TopicAnalyzer(DictionaryLoader.loadAll(DictionaryLoader.FOLDER));
        try {
            AnalysisResult result = analyzer.analyzeFile(path);
            System.out.println(ReportWriter.buildReport(result, false));
            String saved = ReportWriter.save(result);
            System.out.println("Статистика сохранена в файл: " + saved);
            return 0;
        } catch (AnalyzerException e) {
            log.warn("Анализ не завершён");
            System.err.println("Ошибка: " + e.getMessage());
            return 1;
        }
    }
}
