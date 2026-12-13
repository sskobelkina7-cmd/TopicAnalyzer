package analyzer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.*;
import java.nio.charset.*;
import java.util.zip.ZipInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

/**
 * Чтение и запись файлов: txt, doc, docx.
 */
public class FileManager {

    static final int MAX_DICTIONARY_BYTES = 64 * 1024;
    private static final int MAX_TEXT_LENGTH = 1_000_000;
    private static final int MAX_DOCX_BYTES = 20 * 1024 * 1024;
    private static final int MAX_DOCX_PARTS = 1000;

    private static final Logger log = LogManager.getLogger(FileManager.class);

    /**
     * Читает текст из файла. Формат определяется по расширению.
     *
     * @param path путь к файлу
     * @return текст файла
     * @throws AnalyzerException если файл не удалось прочитать
     */
    public static String readText(String path) throws AnalyzerException {
        try (InputStream input = Files.newInputStream(Path.of(path))) {
            byte[] data = input.readNBytes(Validator.MAX_BYTES + 1);
            if (data.length > Validator.MAX_BYTES) {
                throw new AnalyzerException("Файл превышает лимит 5 МБ");
            }
            String name = path.toLowerCase(java.util.Locale.ROOT);
            String text;
            if (name.endsWith(".docx")) {
                checkArchive(data);
                text = readDocx(data);
            } else if (name.endsWith(".doc")) {
                text = readDoc(data);
            } else {
                text = readTxt(data);
            }
            if (text.length() > MAX_TEXT_LENGTH) {
                throw new AnalyzerException("В документе больше миллиона символов");
            }
            return text;
        } catch (IOException | RuntimeException e) {
            log.error("Ошибка чтения документа", e);
            throw new AnalyzerException("Не удалось прочитать файл (возможно, он повреждён): " + path);
        }
    }

    /** Проверяет суммарный объём распакованных частей DOCX до передачи в POI. */
    private static void checkArchive(byte[] data) throws IOException, AnalyzerException {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(data))) {
            byte[] buffer = new byte[8192];
            int total = 0;
            int entries = 0;
            while (zip.getNextEntry() != null) {
                if (++entries > MAX_DOCX_PARTS) {
                    throw new AnalyzerException("В DOCX больше 1000 частей");
                }
                int size;
                while ((size = zip.read(buffer)) != -1) {
                    total += size;
                    if (total > MAX_DOCX_BYTES) {
                        throw new AnalyzerException("Распакованный DOCX превышает 20 971 520 байт");
                    }
                }
            }
        }
    }

    /** Переходит на Windows-1251 только при ошибке декодирования UTF-8. */
    private static String readTxt(byte[] data) {
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(data)).toString();
        } catch (CharacterCodingException e) {
            return new String(data, Charset.forName("windows-1251"));
        }
    }

    /**
     * Читает файл Word в формате docx.
     *
     * @param data содержимое файла
     * @return текст документа
     * @throws IOException ошибка чтения
     */
    private static String readDocx(byte[] data) throws IOException {
        try (ByteArrayInputStream in = new ByteArrayInputStream(data);
             XWPFDocument document = new XWPFDocument(in);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        }
    }

    /**
     * Читает файл Word старого формата doc.
     *
     * @param data содержимое файла
     * @return текст документа
     * @throws IOException ошибка чтения
     */
    private static String readDoc(byte[] data) throws IOException {
        try (ByteArrayInputStream in = new ByteArrayInputStream(data);
             HWPFDocument document = new HWPFDocument(in);
             WordExtractor extractor = new WordExtractor(document)) {
            return extractor.getText();
        }
    }

    /**
     * Читает строки дополнительного словаря с ограничением размера.
     *
     * @param path    путь к файлу
     * @param charset кодировка
     * @return список строк
     * @throws IOException ошибка чтения
     */
    public static ArrayList<String> readLines(String path, String charset) throws IOException {
        ArrayList<String> lines = new ArrayList<String>();
        byte[] bytes;
        try (InputStream input = Files.newInputStream(Path.of(path))) {
            bytes = input.readNBytes(MAX_DICTIONARY_BYTES + 1);
        }
        if (bytes.length > MAX_DICTIONARY_BYTES) {
            throw new IOException("Словарь превышает 65 536 байт");
        }
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(new ByteArrayInputStream(bytes), charset))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.length() > 256 || lines.size() >= 1000) {
                    throw new IOException("Слишком длинная запись или слишком много строк в словаре");
                }
                lines.add(line);
            }
        }
        return lines;
    }

    /** Записывает текст в новый файл UTF-8. Существующий файл не изменяется. */
    public static void writeText(Path path, String text) throws IOException {
        Files.writeString(path, text, StandardOpenOption.CREATE_NEW);
    }
}
