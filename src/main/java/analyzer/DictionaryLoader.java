package analyzer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Загрузка словарей тематик: внутренних (записаны в коде)
 * и внешних (текстовые файлы в папке dictionaries).
 */
public class DictionaryLoader {

    private static final Logger log = LogManager.getLogger(DictionaryLoader.class);

    /** Папка с внешними словарями. */
    public static final String FOLDER = System.getProperty("analyzer.dictionaries", "");

    /**
     * Загружает внутренние словари и дополняет их словами из внешних файлов.
     *
     * @param folder папка с внешними словарями
     * @return список словарей всех тематик
     */
    public static ArrayList<TopicDictionary> loadAll(String folder) {
        ArrayList<TopicDictionary> list = createInternal();
        for (TopicDictionary dictionary : list) {
            loadResource(dictionary);
        }
        if (folder != null && !folder.isBlank() && new File(folder).isAbsolute()) {
            loadExternal(folder, list);
        }
        return list;
    }

    /** Читает поставляемый словарь из ресурсов приложения независимо от каталога запуска. */
    private static void loadResource(TopicDictionary dictionary) {
        String name = "/dictionaries/" + dictionary.getName() + ".txt";
        try (InputStream input = DictionaryLoader.class.getResourceAsStream(name)) {
            if (input == null) {
                throw new IOException("Нет ресурса " + name);
            }
            String text = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            text.lines().forEach(dictionary::addEntry);
        } catch (IOException e) {
            log.warn("Не удалось загрузить словарь " + name, e);
        }
    }

    /**
     * Создаёт внутренние словари шести тематик.
     * Каждый словарь содержит десять записей: основы, термины и выражения.
     *
     * @return список словарей
     */
    public static ArrayList<TopicDictionary> createInternal() {
        ArrayList<TopicDictionary> list = new ArrayList<TopicDictionary>();
        list.add(create("медицина", new String[]{"хирург", "медицин", "болезн", "заболеван",
                "лечени", "пациент", "диагноз", "симптом", "лекарств", "больниц"}));
        list.add(create("история", new String[]{"истори", "монарх", "полковод", "импери",
                "революц", "княжеств", "летопис", "династи", "сражени", "древне"}));
        list.add(create("программирование", new String[]{"программ", "исходн код", "алгоритм",
                "переменн", "функци", "массив", "отладк", "компилятор", "наследован", "java"}));
        list.add(create("сети", new String[]{"локальн сет", "роутер", "сетево", "протокол",
                "маршрутиз", "ip", "tcp", "интернет", "сервер", "трафик"}));
        list.add(create("криптография", new String[]{"криптограф", "шифров", "расшифр",
                "дешифр", "криптоанализ", "хеширов", "хеш функци", "цифров подпис", "rsa", "aes"}));
        list.add(create("финансы", new String[]{"финанс", "бюджет", "выручк", "кредит",
                "налогов", "банков", "инвест", "прибыл", "валютн", "биржев"}));
        return list;
    }

    /**
     * Создаёт словарь тематики из массива слов.
     *
     * @param name  название тематики
     * @param words корни слов и выражения
     * @return словарь
     */
    private static TopicDictionary create(String name, String[] words) {
        TopicDictionary dictionary = new TopicDictionary(name);
        dictionary.addEntries(words);
        return dictionary;
    }

    /**
     * Читает все txt-файлы из папки внешних словарей.
     * Имя файла - название тематики, например «медицина.txt».
     *
     * @param folder папка со словарями
     * @param list   список словарей, который нужно дополнить
     */
    private static void loadExternal(String folder, ArrayList<TopicDictionary> list) {
        File dir = new File(folder);
        File[] files = dir.listFiles();
        if (!dir.isDirectory() || files == null) {
            log.warn("Папка внешних словарей не найдена, используются только внутренние: "
                    + dir.getAbsolutePath());
            return;
        }
        java.util.Arrays.stream(files)
                .filter(File::isFile)
                .filter(file -> file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".txt"))
                .sorted()
                .limit(20)
                .forEach(file -> loadFile(file, list));
    }

    /**
     * Читает один файл словаря и добавляет его слова к нужной тематике.
     *
     * @param file файл словаря
     * @param list список словарей
     */
    private static void loadFile(File file, ArrayList<TopicDictionary> list) {
        String fileName = file.getName();
        String topic = fileName.substring(0, fileName.length() - 4).toLowerCase();
        try {
            ArrayList<String> lines = FileManager.readLines(file.getPath(), "UTF-8");
            TopicDictionary dictionary = findOrCreate(topic, list);
            for (String line : lines) {
                dictionary.addEntry(line);
            }
            log.info("Загружен словарь " + fileName + ", всего записей: "
                    + dictionary.getEntries().size());
        } catch (IOException e) {
            log.error("Не удалось прочитать словарь " + fileName, e);
        }
    }

    /**
     * Ищет словарь по названию тематики. Если его нет - создаёт новый.
     *
     * @param topic название тематики
     * @param list  список словарей
     * @return найденный или новый словарь
     */
    private static TopicDictionary findOrCreate(String topic, ArrayList<TopicDictionary> list) {
        for (TopicDictionary dictionary : list) {
            if (dictionary.getName().equals(topic)) {
                return dictionary;
            }
        }
        TopicDictionary dictionary = new TopicDictionary(topic);
        list.add(dictionary);
        return dictionary;
    }
}
