package analyzer;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Результат проверки текста по словарю одной тематики.
 */
public class TopicResult {

    private String topic;
    private int matchedWords;
    private double percent;
    /** Сколько раз встретилась каждая запись словаря. */
    private HashMap<String, Integer> counts = new HashMap<String, Integer>();
    /** Найденные записи в порядке первого появления (для вывода статистики). */
    private ArrayList<String> found = new ArrayList<String>();
    /** Все проверенные записи словаря (для полной статистики в файле). */
    private ArrayList<String> checked;

    /**
     * Создаёт пустой результат для тематики.
     *
     * @param topic   название тематики
     * @param checked записи словаря, которые проверяются в тексте
     */
    public TopicResult(String topic, ArrayList<String> checked) {
        this.topic = topic;
        this.checked = checked;
    }

    /**
     * Учитывает одно найденное вхождение записи словаря.
     *
     * @param entry      найденный корень или выражение
     * @param wordsCount число ранее не учтённых позиций
     */
    public void addHit(String entry, int wordsCount) {
        Integer count = counts.get(entry);
        if (count == null) {
            count = 0;
            found.add(entry);
        }
        counts.put(entry, count + 1);
        matchedWords += wordsCount;
    }

    /**
     * Считает процент слов тематики от общего числа слов текста.
     *
     * @param totalWords общее число слов в тексте
     */
    public void calcPercent(int totalWords) {
        percent = matchedWords * 100.0 / totalWords;
    }

    /**
     * Возвращает название тематики.
     *
     * @return название тематики
     */
    public String getTopic() {
        return topic;
    }

    /**
     * Возвращает число слов текста, относящихся к тематике.
     *
     * @return число слов
     */
    public int getMatchedWords() {
        return matchedWords;
    }

    /**
     * Возвращает процент слов тематики.
     *
     * @return процент от 0 до 100
     */
    public double getPercent() {
        return percent;
    }

    /**
     * Возвращает найденные записи словаря.
     *
     * @return список найденных корней и выражений
     */
    public ArrayList<String> getFound() {
        return found;
    }

    /**
     * Возвращает все проверенные записи словаря.
     *
     * @return список корней и выражений словаря
     */
    public ArrayList<String> getChecked() {
        return checked;
    }

    /**
     * Возвращает число вхождений записи словаря.
     *
     * @param entry корень или выражение
     * @return число вхождений (0, если не найдено)
     */
    public int getCount(String entry) {
        Integer count = counts.get(entry);
        if (count == null) {
            return 0;
        }
        return count;
    }
}
