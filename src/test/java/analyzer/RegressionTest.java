package analyzer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/** Проверки ошибок, обнаруженных при запуске готового приложения. */
class RegressionTest {
    @TempDir Path dir;

    /** Символ замены сам по себе допустим в UTF-8. */
    @Test
    void validUtf8() throws Exception {
        String text = "пациент � диагноз";
        Path file = Files.writeString(dir.resolve("пример.txt"), text);
        assertEquals(text, FileManager.readText(file.toString()));
    }

    /** Цифры не образуют слово, но возможны внутри термина. */
    @Test
    void numbers() {
        assertEquals(List.of("пациент", "ipv6"), TextParser.splitWords("123 456 пациент IPv6"));
    }

    /** Вложенные слова учитываются отдельно без двойного подсчёта процента. */
    @Test
    void overlappingTerms() throws Exception {
        TopicDictionary topic = new TopicDictionary("сети");
        topic.addEntries(new String[]{"сервер", "почтовый сервер", "сервер сети"});
        TopicAnalyzer analyzer = new TopicAnalyzer(new ArrayList<>(List.of(topic)));
        TopicResult result = analyzer.analyzeText("почтовый сервер сети").getBest();
        assertEquals(1, result.getCount("сервер"));
        assertEquals(1, result.getCount("почтовый сервер"));
        assertEquals(1, result.getCount("сервер сети"));
        assertEquals(100.0, result.getPercent());
    }

    /** Существующий отчёт сохраняется без изменений. */
    @Test
    void uniqueReports() throws Exception {
        AnalysisResult result = new TopicAnalyzer(DictionaryLoader.createInternal()).analyzeText("диагноз");
        result.setFileName("пример.txt");
        Path first = Path.of(ReportWriter.save(result, dir));
        Files.writeString(first, "первый");
        Path second = Path.of(ReportWriter.save(result, dir));
        assertNotEquals(first, second);
        assertEquals("первый", Files.readString(first));
        assertTrue(Files.readString(second).contains("медицина"));
    }

    /** Проверка ограничения до разбора. */
    @Test
    void largeFile() throws Exception {
        Path file = Files.write(dir.resolve("large.txt"), new byte[5_000_000]);
        Validator.checkFile(file.toString());
        Files.write(file, new byte[1], java.nio.file.StandardOpenOption.APPEND);
        assertThrows(AnalyzerException.class, () -> Validator.checkFile(file.toString()));
        assertThrows(AnalyzerException.class, () -> FileManager.readText(file.toString()));
    }

    /** Проверка лимита извлечённого текста. */
    @Test
    void textLimit() throws Exception {
        Path file = Files.writeString(dir.resolve("text.txt"), "я".repeat(1_000_001));
        assertThrows(AnalyzerException.class, () -> FileManager.readText(file.toString()));
    }

    /** Проверка ограничения распакованного объёма. */
    @Test
    void archiveLimit() throws Exception {
        Path file = dir.resolve("large.docx");
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(file))) {
            zip.putNextEntry(new ZipEntry("word/document.xml"));
            byte[] block = new byte[8192];
            for (int i = 0; i < 2561; i++) {
                zip.write(block);
            }
        }
        AnalyzerException error = assertThrows(AnalyzerException.class, () -> FileManager.readText(file.toString()));
        assertTrue(error.getMessage().contains("20 971 520 байт"));
    }

    /** Ошибка консоли должна отличаться от успешного завершения. */
    @Test
    void consoleError() {
        assertNotEquals(0, ConsoleApp.run("samples/empty.txt"));
    }

    /** Встроенный ресурс дополняет минимальный словарь. */
    @Test
    void bundledDictionary() {
        assertTrue(DictionaryLoader.loadAll("").get(0).getEntries().size() > 10);
    }

    /** При ошибке сохранения вычисленная тема остаётся доступна. */
    @Test
    void reportFailure() throws Exception {
        Path file = Files.createFile(dir.resolve("занято"));
        AnalysisResult result = new TopicAnalyzer(DictionaryLoader.createInternal()).analyzeText("пациент");
        result.setFileName("данные.txt");
        assertThrows(AnalyzerException.class, () -> ReportWriter.save(result, file));
        assertEquals("медицина", result.getTopicName());
    }

    /** Внешний словарь загружается из явно заданного каталога. */
    @Test
    void explicitDictionary() throws Exception {
        Files.writeString(dir.resolve("медицина.txt"), "тестовоеслово");
        String text = "тестовоеслово";
        TopicAnalyzer analyzer = new TopicAnalyzer(DictionaryLoader.loadAll(dir.toString()));
        assertEquals("медицина", analyzer.analyzeText(text).getTopicName());
        TopicAnalyzer standard = new TopicAnalyzer(DictionaryLoader.loadAll(""));
        assertEquals(AnalysisResult.UNKNOWN, standard.analyzeText(text).getTopicName());
    }

    /** Ограничение для дополнительных словарей действует и при прямом чтении. */
    @Test
    void dictionaryLimit() throws Exception {
        Path file = Files.write(dir.resolve("dict.txt"), new byte[FileManager.MAX_DICTIONARY_BYTES + 1]);
        assertThrows(java.io.IOException.class, () -> FileManager.readLines(file.toString(), "UTF-8"));
    }

    /** Число уточняет название стандарта, но не увеличивает число слов. */
    @Test
    void standardNumber() throws Exception {
        TopicAnalyzer analyzer = new TopicAnalyzer(DictionaryLoader.loadAll(""));
        AnalysisResult result = analyzer.analyzeText("ГОСТ 28147-89");
        assertEquals(1, result.getTotalWords());
        assertEquals(1, result.getBest().getCount("гост 28147"));
        assertEquals(100.0, result.getBest().getPercent());
        assertNull(analyzer.analyzeText("ГОСТ 281470").getBest());
        assertNull(analyzer.analyzeText("ГОСТ").getBest());
    }

    /** Числа не должны склеивать две части выражения. */
    @Test
    void numericSeparator() throws Exception {
        TopicAnalyzer analyzer = new TopicAnalyzer(DictionaryLoader.createInternal());
        assertNull(analyzer.analyzeText("цифровая 12 подпись").getBest());
        assertThrows(AnalyzerException.class, () -> analyzer.analyzeText("123 456"));
    }
}
