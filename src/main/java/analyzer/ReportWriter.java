package analyzer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.*;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Формирование отчёта со статистикой и сохранение его в файл.
 */
public class ReportWriter {

    private static final Logger log = LogManager.getLogger(ReportWriter.class);

    /** Папка, куда сохраняются отчёты. */
    public static final String FOLDER = Path.of(System.getProperty("user.home"), "TopicAnalyzer", "results").toString();

    /**
     * Составляет текст отчёта: проценты по тематикам и число вхождений слов.
     *
     * @param result     итог анализа
     * @param allEntries true - все проверенные записи словарей (с нулями), false - только найденные
     * @return текст отчёта
     */
    public static String buildReport(AnalysisResult result, boolean allEntries) {
        StringBuilder report = new StringBuilder();
        report.append("Файл: ").append(result.getFileName()).append('\n');
        report.append("Всего слов в тексте: ").append(result.getTotalWords()).append("\n\n");
        report.append(String.format("%-20s %-14s %s\n", "Тематика", "Найдено слов", "Процент"));
        for (TopicResult topic : result.getTopics()) {
            report.append(String.format("%-20s %-14d %.2f %%\n",
                    topic.getTopic(), topic.getMatchedWords(), topic.getPercent()));
        }
        report.append("\nРезультат: ").append(result.getTopicName()).append("\n\n");
        if (allEntries) {
            report.append("Число вхождений каждого проверенного слова (выражения):\n");
        } else {
            report.append("Число вхождений каждого найденного слова (выражения):\n");
        }
        int written = 0;
        for (TopicResult topic : result.getTopics()) {
            ArrayList<String> entries = topic.getFound();
            if (allEntries) {
                entries = topic.getChecked();
            }
            if (entries.size() > 0) {
                appendTopicWords(report, topic, entries);
                written++;
            }
        }
        if (written == 0) {
            report.append("  нет\n");
        }
        return report.toString();
    }

    /**
     * Добавляет в отчёт слова одной тематики и число их вхождений.
     *
     * @param report  отчёт
     * @param topic   результат по тематике
     * @param entries какие записи словаря вывести
     */
    private static void appendTopicWords(StringBuilder report, TopicResult topic,
                                         ArrayList<String> entries) {
        report.append("[").append(topic.getTopic()).append("]\n");
        for (String entry : entries) {
            report.append("  ").append(entry).append(" - ")
                    .append(topic.getCount(entry)).append('\n');
        }
    }

    /**
     * Сохраняет отчёт в папку results.
     *
     * @param result итог анализа
     * @return путь к сохранённому файлу
     * @throws AnalyzerException если файл не удалось записать
     */
    public static String save(AnalysisResult result) throws AnalyzerException {
        return save(result, Path.of(FOLDER));
    }

    /** Создаёт новый файл, даже если несколько отчётов сохраняются одновременно. */
    static String save(AnalysisResult result, Path dir) throws AnalyzerException {
        try {
            Files.createDirectories(dir);
            String name = Path.of(result.getFileName()).getFileName().toString();
            String report = buildReport(result, true);
            for (int number = 1; number <= 10000; number++) {
                String suffix = number == 1 ? "" : "_" + number;
                Path file = dir.resolve(name + "_stat" + suffix + ".txt");
                try {
                    FileManager.writeText(file, report);
                    return file.toAbsolutePath().toString();
                } catch (FileAlreadyExistsException occupied) {
                    // Пробуем следующий номер без перезаписи существующего файла.
                }
            }
            throw new IOException("Слишком много одноимённых отчётов");
        } catch (IOException | SecurityException e) {
            log.error("Ошибка записи отчёта", e);
            throw new AnalyzerException("Не удалось сохранить отчёт в " + dir);
        }
    }
}
