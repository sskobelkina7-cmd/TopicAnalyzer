package analyzer;

import java.util.ArrayList;
import java.util.StringTokenizer;

/**
 * Разбор текста на отдельные слова.
 */
public class TextParser {

    /**
     * Символы, которые разделяют слова: пробелы, знаки препинания, скобки, кавычки.
     * В конце - неразрывный пробел (код 00A0) и метка порядка байтов BOM (код FEFF).
     */
    private static final String DELIMITERS =
            " \t\n\r\f.,;:!?()[]{}<>\"'«»„“”—–-/\\|*=_№%…\u00A0\uFEFF";

    /**
     * Приводит текст к единому виду: нижний регистр, буква «ё» заменяется на «е».
     *
     * @param text исходный текст
     * @return обработанный текст
     */
    public static String normalize(String text) {
        return text.toLowerCase(java.util.Locale.ROOT).replace('ё', 'е');
    }

    /** Выделяет слова и числа. Номер может входить в название стандарта. */
    public static ArrayList<String> splitTokens(String text) {
        ArrayList<String> tokens = new ArrayList<>();
        StringTokenizer tokenizer = new StringTokenizer(normalize(text), DELIMITERS);
        while (tokenizer.hasMoreTokens()) {
            tokens.add(tokenizer.nextToken());
        }
        return tokens;
    }

    /** Слова и обозначения вроде IPv6 содержат хотя бы одну букву. */
    public static boolean isWord(String token) {
        return token.codePoints().anyMatch(Character::isLetter);
    }

    /** Возвращает только слова, без отдельных чисел и символов. */
    public static ArrayList<String> splitWords(String text) {
        ArrayList<String> words = splitTokens(text);
        words.removeIf(token -> !isWord(token));
        return words;
    }
}
