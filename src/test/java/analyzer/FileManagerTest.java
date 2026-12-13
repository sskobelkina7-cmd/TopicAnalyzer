package analyzer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты чтения файлов разных форматов на образцах из папки samples.
 */
public class FileManagerTest {

    private TopicAnalyzer analyzer =
            new TopicAnalyzer(DictionaryLoader.loadAll(DictionaryLoader.FOLDER));

    /** Файл docx читается, тематика определяется. */
    @Test
    public void docxFileIsRead() throws AnalyzerException {
        AnalysisResult result = analyzer.analyzeFile("samples/history.docx");
        assertEquals("история", result.getTopicName());
    }

    /** Старый формат doc читается, тематика определяется. */
    @Test
    public void docFileIsRead() throws AnalyzerException {
        AnalysisResult result = analyzer.analyzeFile("samples/networks.doc");
        assertEquals("сети", result.getTopicName());
    }

    /** Файл txt в кодировке windows-1251 читается без искажения букв. */
    @Test
    public void windows1251TxtIsRead() throws AnalyzerException {
        String text = FileManager.readText("samples/programming.txt");
        assertTrue(text.contains("программ"));
        AnalysisResult result = analyzer.analyzeText(text);
        assertEquals("программирование", result.getTopicName());
    }
}
