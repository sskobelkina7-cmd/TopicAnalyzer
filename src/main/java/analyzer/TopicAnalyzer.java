package analyzer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.ArrayList;

/**
 * Определение тематики текста по словарям ключевых слов.
 */
public class TopicAnalyzer {

    private static final Logger log = LogManager.getLogger(TopicAnalyzer.class);

    /** Записи из одного слова такой длины и короче сравниваются со словом целиком. */
    public static final int SHORT_ENTRY = 5;

    private ArrayList<TopicDictionary> dictionaries;

    /**
     * Создаёт анализатор с набором словарей.
     *
     * @param dictionaries словари тематик
     */
    public TopicAnalyzer(ArrayList<TopicDictionary> dictionaries) {
        this.dictionaries = dictionaries;
    }

    /**
     * Проверяет файл, читает его и анализирует текст.
     *
     * @param path путь к файлу
     * @return итог анализа
     * @throws AnalyzerException если файл нельзя прочитать или в нём нет слов
     */
    public AnalysisResult analyzeFile(String path) throws AnalyzerException {
        Validator.checkFile(path);
        log.info("Начат анализ документа");
        String text = FileManager.readText(path.trim());
        AnalysisResult result = analyzeText(text);
        result.setFileName(new File(path.trim()).getName());
        log.info("Результат: " + result.getTopicName());
        return result;
    }

    /**
     * Анализирует текст по всем словарям.
     *
     * @param text текст для анализа
     * @return итог анализа
     * @throws AnalyzerException если в тексте нет слов
     */
    public AnalysisResult analyzeText(String text) throws AnalyzerException {
        ArrayList<String> words = TextParser.splitTokens(text);
        int total = (int) words.stream().filter(TextParser::isWord).count();
        if (total == 0) {
            throw new AnalyzerException("В файле нет слов для анализа");
        }
        ArrayList<TopicResult> results = new ArrayList<TopicResult>();
        for (TopicDictionary dictionary : dictionaries) {
            results.add(countTopic(dictionary, words, total));
        }
        return new AnalysisResult(total, results);
    }

    /**
     * Проходит по словам текста и считает вхождения записей одного словаря.
     *
     * @param dictionary словарь тематики
     * @param words      слова и числа текста
     * @param total      число слов без отдельных чисел
     * @return результат по тематике
     */
    private TopicResult countTopic(TopicDictionary dictionary, ArrayList<String> words, int total) {
        ArrayList<String> entries = dictionary.getEntries();
        TopicResult result = new TopicResult(dictionary.getName(), entries);
        ArrayList<ArrayList<String>> roots = splitEntries(entries);
        // До этой границы слова предыдущего совпадения уже вошли в процент.
        int coveredUntil = 0;
        for (int i = 0; i < words.size(); i++) {
            for (int k = 0; k < entries.size(); k++) {
                if (matchesAt(words, i, roots.get(k))) {
                    int end = i + roots.get(k).size();
                    int added = 0;
                    for (int j = Math.max(i, coveredUntil); j < end; j++) {
                        if (TextParser.isWord(words.get(j))) {
                            added++;
                        }
                    }
                    result.addHit(entries.get(k), added);
                    coveredUntil = Math.max(coveredUntil, end);
                }
            }
        }
        result.calcPercent(total);
        return result;
    }

    /**
     * Разбивает каждую запись словаря на корни (заранее, один раз на словарь).
     *
     * @param entries записи словаря
     * @return список корней для каждой записи
     */
    private ArrayList<ArrayList<String>> splitEntries(ArrayList<String> entries) {
        ArrayList<ArrayList<String>> roots = new ArrayList<ArrayList<String>>();
        for (String entry : entries) {
            roots.add(TextParser.splitTokens(entry));
        }
        return roots;
    }

    /**
     * Проверяет, что слова текста начиная с позиции start начинаются с заданных корней.
     * Так находятся и склонённые слова: корень «болезн» совпадёт с «болезнями».
     * Короткая запись из одного слова (не длиннее SHORT_ENTRY символов) должна
     * совпасть со словом целиком, иначе «ip» совпало бы с «iphone».
     *
     * @param words слова текста
     * @param start позиция первого слова
     * @param roots корни (одно слово или выражение)
     * @return true, если все слова совпали
     */
    public static boolean matchesAt(ArrayList<String> words, int start, ArrayList<String> roots) {
        if (roots.size() == 0 || start + roots.size() > words.size()) {
            return false;
        }
        if (roots.size() == 1 && roots.get(0).length() <= SHORT_ENTRY) {
            return words.get(start).equals(roots.get(0));
        }
        for (int j = 0; j < roots.size(); j++) {
            String root = roots.get(j);
            String word = words.get(start + j);
            if (!word.startsWith(root) || (Character.isDigit(root.charAt(0)) && !word.equals(root))) {
                return false;
            }
        }
        return true;
    }
}
