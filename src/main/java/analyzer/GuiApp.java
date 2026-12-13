package analyzer;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

/**
 * Графический интерфейс на JavaFX: выбор файла, результат, диаграмма и статистика.
 */
public class GuiApp extends Application {

    private static final Logger log = LogManager.getLogger(GuiApp.class);

    private TopicAnalyzer analyzer;
    private HBox fileRow;
    private TextField pathField = new TextField();
    private Label resultLabel = new Label("Выберите файл и нажмите «Анализировать»");
    private BarChart<String, Number> chart;
    private TextArea statsArea = new TextArea();

    /**
     * Создаёт и показывает главное окно.
     *
     * @param stage окно приложения
     */
    @Override
    public void start(Stage stage) {
        fileRow = createFileRow(stage);
        chart = createChart();
        statsArea.setEditable(false);
        statsArea.setPrefHeight(220);
        statsArea.setStyle("-fx-font-family: 'Monospaced';");
        resultLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox root = new VBox(10, fileRow, resultLabel, chart, statsArea);
        root.setPadding(new Insets(10));
        stage.setScene(new Scene(root, 850, 700));
        stage.setTitle("Анализатор тематики текста");
        stage.show();
    }

    /**
     * Создаёт строку с полем пути и кнопками.
     *
     * @param stage окно (нужно для диалога выбора файла)
     * @return панель с элементами
     */
    private HBox createFileRow(final Stage stage) {
        pathField.setPromptText("Путь к файлу txt, doc или docx");
        pathField.setPrefWidth(560);
        Button browseButton = new Button("Обзор...");
        browseButton.setOnAction(new EventHandler<ActionEvent>() {
            /** Нажатие кнопки «Обзор...» - выбор файла. */
            public void handle(ActionEvent event) {
                chooseFile(stage);
            }
        });
        Button analyzeButton = new Button("Анализировать");
        analyzeButton.setOnAction(new EventHandler<ActionEvent>() {
            /** Нажатие кнопки «Анализировать» - запуск анализа. */
            public void handle(ActionEvent event) {
                runAnalysis();
            }
        });
        return new HBox(10, pathField, browseButton, analyzeButton);
    }

    /**
     * Создаёт пустую столбчатую диаграмму.
     *
     * @return диаграмма
     */
    private BarChart<String, Number> createChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Тематика");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Процент слов, %");
        BarChart<String, Number> barChart = new BarChart<String, Number>(xAxis, yAxis);
        barChart.setTitle("Процентное вхождение слов тематик");
        barChart.setLegendVisible(false);
        // Без анимации подписи и столбцы при обновлении данных не «слипаются»
        barChart.setAnimated(false);
        xAxis.setAnimated(false);
        return barChart;
    }

    /**
     * Открывает диалог выбора файла.
     *
     * @param stage окно приложения
     */
    private void chooseFile(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt", "*.doc", "*.docx"));
        File file = chooser.showOpenDialog(stage);
        if (file != null) {
            pathField.setText(file.getAbsolutePath());
        }
    }

    /**
     * Запускает анализ выбранного файла и показывает результат.
     */
    private void runAnalysis() {
        String path = pathField.getText();
        fileRow.setDisable(true);
        resultLabel.setText("Идёт анализ…");
        statsArea.clear();
        chart.getData().clear();
        Task<AnalysisResult> task = new Task<>() {
            /** Читает файл и сохраняет статистику вне потока интерфейса. */
            @Override
            protected AnalysisResult call() throws AnalyzerException {
                if (analyzer == null) {
                    analyzer = new TopicAnalyzer(DictionaryLoader.loadAll(DictionaryLoader.FOLDER));
                }
                AnalysisResult result = analyzer.analyzeFile(path);
                try {
                    updateMessage("Статистика сохранена в файл: " + ReportWriter.save(result));
                } catch (AnalyzerException e) {
                    updateMessage(e.getMessage());
                }
                return result;
            }
        };
        task.setOnSucceeded(event -> {
            fileRow.setDisable(false);
            showResult(task.getValue(), task.getMessage());
        });
        task.setOnFailed(event -> {
            fileRow.setDisable(false);
            resultLabel.setText("Анализ не выполнен");
            Throwable error = task.getException();
            log.warn("Анализ не завершён");
            showError(error instanceof AnalyzerException ? error.getMessage() : "Ошибка обработки документа");
        });
        Thread worker = new Thread(task, "document-analysis");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Выводит результат анализа в окно.
     *
     * @param result итог анализа
     * @param saved  сообщение о сохранении
     */
    private void showResult(AnalysisResult result, String saved) {
        resultLabel.setText("Тематика текста: " + result.getTopicName());
        statsArea.setText(ReportWriter.buildReport(result, false)
                + "\n" + saved);
        updateChart(result);
    }

    /**
     * Перерисовывает диаграмму по результатам анализа.
     *
     * @param result итог анализа
     */
    private void updateChart(AnalysisResult result) {
        XYChart.Series<String, Number> series = new XYChart.Series<String, Number>();
        for (TopicResult topic : result.getTopics()) {
            series.getData().add(new XYChart.Data<String, Number>(topic.getTopic(), topic.getPercent()));
        }
        chart.getData().clear();
        chart.getData().add(series);
    }

    /**
     * Показывает окно с сообщением об ошибке.
     *
     * @param message текст ошибки
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
