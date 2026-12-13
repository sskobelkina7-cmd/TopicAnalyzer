package analyzer;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Тесты определения тематики.
 */
public class TopicAnalyzerTest {

    private TopicAnalyzer analyzer = new TopicAnalyzer(DictionaryLoader.createInternal());

    /** Медицинский текст определяется как «медицина». */
    @Test
    public void medicalTextIsMedicine() throws AnalyzerException {
        AnalysisResult result = analyzer.analyzeText(
                "Врач поставил пациенту диагноз и назначил лечение в больнице.");
        assertEquals("медицина", result.getTopicName());
    }

    /** Текст о сетях определяется как «сети». */
    @Test
    public void networkTextIsNetworks() throws AnalyzerException {
        AnalysisResult result = analyzer.analyzeText(
                "Маршрутизатор передаёт трафик между сетями по протоколу TCP/IP.");
        assertEquals("сети", result.getTopicName());
    }

    /** Склонённые формы слова находятся по корню. */
    @Test
    public void declinedWordsAreFoundByRoot() throws AnalyzerException {
        AnalysisResult result = analyzer.analyzeText("болезнь болезни болезнями");
        TopicResult medicine = result.getBest();
        assertEquals(3, medicine.getCount("болезн"));
        assertEquals(100.0, medicine.getPercent(), 0.001);
    }

    /** Выражение находится в другом падеже. */
    @Test
    public void phraseIsFoundInDeclinedForm() throws AnalyzerException {
        AnalysisResult result = analyzer.analyzeText("Документ заверен цифровой подписью.");
        assertEquals("криптография", result.getTopicName());
        assertEquals(1, result.getBest().getCount("цифров подпис"));
    }

    /** Текст без слов тематик - «тематика не определена». */
    @Test
    public void textWithoutTopicWordsIsUnknown() throws AnalyzerException {
        AnalysisResult result = analyzer.analyzeText("Сегодня солнечно и тепло.");
        assertEquals(AnalysisResult.UNKNOWN, result.getTopicName());
    }

    /** Для текста без слов выбрасывается исключение. */
    @Test
    public void emptyTextThrowsError() {
        try {
            analyzer.analyzeText(" ... ");
            fail("Ожидалась ошибка для пустого текста");
        } catch (AnalyzerException e) {
            assertEquals("В файле нет слов для анализа", e.getMessage());
        }
    }

    /** Короткая запись совпадает только с целым словом. */
    @Test
    public void shortEntryMatchesWholeWordOnly() {
        ArrayList<String> words = TextParser.splitWords("ip iphone");
        ArrayList<String> roots = TextParser.splitWords("ip");
        assertTrue(TopicAnalyzer.matchesAt(words, 0, roots));
        assertFalse(TopicAnalyzer.matchesAt(words, 1, roots));
    }

    /** Посторонние слова, похожие на слова словаря, не засчитываются. */
    @Test
    public void similarWordsAreNotCounted() throws AnalyzerException {
        AnalysisResult result = analyzer.analyzeText(
                "Студенты в классной аудитории ели на банкете, кодекс лежал рядом с iPhone.");
        assertEquals(AnalysisResult.UNKNOWN, result.getTopicName());
    }

    /** При равных процентах тематика не выбирается, выводятся обе тематики. */
    @Test
    public void equalPercentsGiveUnknown() throws AnalyzerException {
        AnalysisResult result = analyzer.analyzeText("Хирург взял кредит.");
        assertEquals(AnalysisResult.UNKNOWN + " (равные проценты: медицина, финансы)",
                result.getTopicName());
        assertNull(result.getBest());
    }

    /** Метод matchesAt проверяет все корни выражения. */
    @Test
    public void matchesAtChecksAllRoots() {
        ArrayList<String> words = TextParser.splitWords("высокое артериальное давление");
        ArrayList<String> roots = TextParser.splitWords("артериальн давлен");
        assertTrue(TopicAnalyzer.matchesAt(words, 1, roots));
        assertFalse(TopicAnalyzer.matchesAt(words, 0, roots));
    }
}
