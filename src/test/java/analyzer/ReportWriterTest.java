package analyzer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты составления отчёта со статистикой.
 */
public class ReportWriterTest {

    /** В полном отчёте есть все проверенные слова, в кратком - только найденные. */
    @Test
    public void fullReportContainsAllCheckedWords() throws AnalyzerException {
        TopicAnalyzer analyzer = new TopicAnalyzer(DictionaryLoader.createInternal());
        AnalysisResult result = analyzer.analyzeText("Врач лечит пациента.");
        String full = ReportWriter.buildReport(result, true);
        String brief = ReportWriter.buildReport(result, false);
        assertTrue(full.contains("  пациент - 1"));
        assertTrue(full.contains("  больниц - 0"));
        assertTrue(brief.contains("  пациент - 1"));
        assertFalse(brief.contains("  больниц - 0"));
    }

    /** Если ни одно слово не найдено, вместо пустого списка выводится «нет». */
    @Test
    public void emptyListShowsNo() throws AnalyzerException {
        TopicAnalyzer analyzer = new TopicAnalyzer(DictionaryLoader.createInternal());
        AnalysisResult result = analyzer.analyzeText("Сегодня солнечно и тепло.");
        String brief = ReportWriter.buildReport(result, false);
        assertTrue(brief.endsWith("(выражения):\n  нет\n"));
    }
}
