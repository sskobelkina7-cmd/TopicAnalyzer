package analyzer;

import java.io.File;

/**
 * Проверка входного файла перед анализом.
 */
public class Validator {

    static final int MAX_BYTES = 5_000_000;

    /** Расширения файлов, которые умеет читать программа. */
    private static final String[] FORMATS = {".txt", ".doc", ".docx"};

    /**
     * Проверяет путь к файлу. Если что-то не так, выбрасывает ошибку с понятным текстом.
     *
     * @param path путь к файлу
     * @throws AnalyzerException если файл нельзя анализировать
     */
    public static void checkFile(String path) throws AnalyzerException {
        if (path == null || path.trim().length() == 0) {
            throw new AnalyzerException("Путь к файлу не указан");
        }
        File file = new File(path.trim());
        if (!file.exists()) {
            throw new AnalyzerException("Файл не найден: " + path
                    + " (если путь содержит пробелы, возьмите его в кавычки)");
        }
        if (!file.isFile()) {
            throw new AnalyzerException("Указан не файл, а папка: " + path);
        }
        if (!isSupportedFormat(file.getName())) {
            throw new AnalyzerException("Неподдерживаемый формат файла. Допустимы: txt, doc, docx");
        }
        if (file.length() == 0) {
            throw new AnalyzerException("Файл пустой: " + path);
        }
        if (file.length() > MAX_BYTES) {
            throw new AnalyzerException("Файл превышает лимит 5 МБ");
        }
        if (!file.canRead()) {
            throw new AnalyzerException("Нет прав на чтение файла: " + path);
        }
    }

    /**
     * Проверяет расширение файла.
     *
     * @param fileName имя файла
     * @return true, если формат поддерживается
     */
    public static boolean isSupportedFormat(String fileName) {
        String name = fileName.toLowerCase();
        for (String format : FORMATS) {
            if (name.endsWith(format)) {
                return true;
            }
        }
        return false;
    }
}
