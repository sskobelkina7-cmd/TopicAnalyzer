package analyzer;

import java.util.ArrayList;

/**
 * Итог анализа текста: результаты по всем тематикам.
 */
public class AnalysisResult {

    /** Текст, который выводится, если ни одно слово не найдено в словарях. */
    public static final String UNKNOWN = "тематика не определена";

    private String fileName = "";
    private int totalWords;
    private ArrayList<TopicResult> topics;

    /**
     * Создаёт итог анализа.
     *
     * @param totalWords общее число слов в тексте
     * @param topics     результаты по каждой тематике
     */
    public AnalysisResult(int totalWords, ArrayList<TopicResult> topics) {
        this.totalWords = totalWords;
        this.topics = topics;
    }

    /**
     * Находит тематики с наибольшим числом найденных слов (то есть с наибольшим процентом).
     *
     * @return список лидеров: пустой, если слов тематик нет; больше одной при равенстве
     */
    public ArrayList<TopicResult> getLeaders() {
        ArrayList<TopicResult> leaders = new ArrayList<TopicResult>();
        int max = 0;
        for (TopicResult topic : topics) {
            if (topic.getMatchedWords() > max) {
                max = topic.getMatchedWords();
                leaders.clear();
                leaders.add(topic);
            } else if (max > 0 && topic.getMatchedWords() == max) {
                leaders.add(topic);
            }
        }
        return leaders;
    }

    /**
     * Находит единственную тематику с наибольшим процентом.
     *
     * @return лучшая тематика или null, если слов тематик нет или у нескольких тематик равный процент
     */
    public TopicResult getBest() {
        ArrayList<TopicResult> leaders = getLeaders();
        if (leaders.size() == 1) {
            return leaders.get(0);
        }
        return null;
    }

    /**
     * Возвращает название определённой тематики.
     *
     * @return название тематики или «тематика не определена» (при равенстве - с перечнем тематик)
     */
    public String getTopicName() {
        ArrayList<TopicResult> leaders = getLeaders();
        if (leaders.size() == 0) {
            return UNKNOWN;
        }
        if (leaders.size() == 1) {
            return leaders.get(0).getTopic();
        }
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < leaders.size(); i++) {
            if (i > 0) {
                names.append(", ");
            }
            names.append(leaders.get(i).getTopic());
        }
        return UNKNOWN + " (равные проценты: " + names + ")";
    }

    /**
     * Возвращает результаты по всем тематикам.
     *
     * @return список результатов
     */
    public ArrayList<TopicResult> getTopics() {
        return topics;
    }

    /**
     * Возвращает общее число слов в тексте.
     *
     * @return число слов
     */
    public int getTotalWords() {
        return totalWords;
    }

    /**
     * Возвращает имя проанализированного файла.
     *
     * @return имя файла
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * Задаёт имя проанализированного файла.
     *
     * @param fileName имя файла
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
