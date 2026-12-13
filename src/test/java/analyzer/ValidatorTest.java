package analyzer;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Тесты проверки входного файла.
 */
public class ValidatorTest {

    /** Проверка допустимых и недопустимых расширений. */
    @Test
    public void supportedFormats() {
        assertTrue(Validator.isSupportedFormat("text.txt"));
        assertTrue(Validator.isSupportedFormat("REPORT.DOCX"));
        assertTrue(Validator.isSupportedFormat("old.doc"));
        assertFalse(Validator.isSupportedFormat("picture.png"));
    }

    /** Для несуществующего файла выбрасывается исключение. */
    @Test
    public void missingFileThrowsError() {
        try {
            Validator.checkFile("нет_такого_файла.txt");
            fail("Ожидалась ошибка: файл не найден");
        } catch (AnalyzerException e) {
            assertTrue(e.getMessage().startsWith("Файл не найден"));
        }
    }

    /** Для пустого файла выбрасывается исключение. */
    @Test
    public void emptyFileThrowsError() throws IOException {
        File file = File.createTempFile("empty", ".txt");
        file.deleteOnExit();
        try {
            Validator.checkFile(file.getPath());
            fail("Ожидалась ошибка: файл пустой");
        } catch (AnalyzerException e) {
            assertTrue(e.getMessage().startsWith("Файл пустой"));
        }
    }

    /** Для пустого пути выбрасывается исключение. */
    @Test
    public void emptyPathThrowsError() {
        try {
            Validator.checkFile("   ");
            fail("Ожидалась ошибка: путь не указан");
        } catch (AnalyzerException e) {
            assertTrue(e.getMessage().startsWith("Путь к файлу не указан"));
        }
    }
}
