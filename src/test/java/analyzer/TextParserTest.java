package analyzer;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Тесты разбора текста на слова.
 */
public class TextParserTest {

    /** Текст приводится к нижнему регистру, «ё» заменяется на «е». */
    @Test
    public void normalizeMakesLowerCaseAndReplacesYo() {
        assertEquals("елка и еж", TextParser.normalize("ЁЛКА и Ёж"));
    }

    /** При разбиении на слова знаки препинания отбрасываются. */
    @Test
    public void splitWordsRemovesPunctuation() {
        ArrayList<String> words = TextParser.splitWords("Привет, мир! Это - «тест».");
        assertEquals(4, words.size());
        assertEquals("привет", words.get(0));
        assertEquals("тест", words.get(3));
    }

    /** Текст без слов даёт пустой список. */
    @Test
    public void splitWordsOfEmptyTextGivesEmptyList() {
        assertEquals(0, TextParser.splitWords("  ,.!  ").size());
    }
}
