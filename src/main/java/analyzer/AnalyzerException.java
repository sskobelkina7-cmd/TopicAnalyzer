package analyzer;

/**
 * Ошибка, о которой нужно понятно сообщить пользователю:
 * файл не найден, неверный формат, пустой файл и т.д.
 */
public class AnalyzerException extends Exception {

    /**
     * Создаёт ошибку с текстом сообщения.
     *
     * @param message текст ошибки для пользователя
     */
    public AnalyzerException(String message) {
        super(message);
    }
}
