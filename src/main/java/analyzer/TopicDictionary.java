package analyzer;

import java.util.ArrayList;

/**
 * Словарь одной тематики: список корней слов и выражений.
 * Выражение - это несколько корней через пробел, например «артериальн давлен».
 */
public class TopicDictionary {

    private String name;
    private ArrayList<String> entries = new ArrayList<String>();

    /**
     * Создаёт пустой словарь тематики.
     *
     * @param name название тематики
     */
    public TopicDictionary(String name) {
        this.name = name;
    }

    /**
     * Возвращает название тематики.
     *
     * @return название тематики
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает все корни и выражения словаря.
     *
     * @return список записей словаря
     */
    public ArrayList<String> getEntries() {
        return entries;
    }

    /**
     * Добавляет корень или выражение. Пустые строки, комментарии (#) и повторы пропускаются.
     * Выражения ставятся в начало списка, чтобы при поиске проверяться раньше одиночных слов.
     *
     * @param entry корень слова или выражение
     */
    public void addEntry(String entry) {
        String clean = TextParser.normalize(entry).trim();
        if (clean.length() == 0 || clean.startsWith("#") || entries.contains(clean)) {
            return;
        }
        if (clean.contains(" ")) {
            entries.add(0, clean);
        } else {
            entries.add(clean);
        }
    }

    /**
     * Добавляет сразу несколько корней или выражений.
     *
     * @param list массив записей
     */
    public void addEntries(String[] list) {
        for (String entry : list) {
            addEntry(entry);
        }
    }
}
