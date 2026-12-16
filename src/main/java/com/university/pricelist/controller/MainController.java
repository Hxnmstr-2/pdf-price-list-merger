package com.university.pricelist.controller;

import com.university.pricelist.model.FileItem;
import com.university.pricelist.service.PdfProcessor;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Контроллер главного окна приложения.
 *
 * <p>Обрабатывает пользовательские действия: добавление файлов, удаление,
 * изменение порядка и запуск формирования тома. Формирование тома
 * выполняется в отдельном потоке, чтобы не блокировать интерфейс.
 *
 * @author Hxnmstr2
 */
public class MainController {

  private static final Logger logger = LoggerFactory.getLogger(MainController.class);

  @FXML
  private TextField volumeNameField;

  @FXML
  private ListView<FileItem> fileListView;

  @FXML
  private ProgressBar progressBar;

  @FXML
  private Label statusLabel;

  private final ObservableList<FileItem> files = FXCollections.observableArrayList();
  private final PdfProcessor processor = PdfProcessor.getInstance();

  /**
  * Инициализирует контроллер после загрузки FXML.
  *
  * <p>Настраивает список файлов и начальные значения элементов интерфейса.
  */
  @FXML
  public void initialize() {
    fileListView.setItems(files);
    progressBar.setProgress(0);
    statusLabel.setText("Готов к работе");
  }

  @FXML
  private void handleAddFiles() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Выберите файлы");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter(
            "Все поддерживаемые файлы",
            "*.pdf", "*.docx", "*.xlsx", "*.png", "*.jpg", "*.jpeg"),
        new FileChooser.ExtensionFilter("PDF файлы", "*.pdf"),
        new FileChooser.ExtensionFilter("Документы Office", "*.docx", "*.xlsx"),
        new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg")
    );

    List<File> selectedFiles = fileChooser.showOpenMultipleDialog(
        volumeNameField.getScene().getWindow());

    if (selectedFiles != null) {
      for (File file : selectedFiles) {
        String name = file.getName();
        String format = name.substring(name.lastIndexOf('.') + 1).toLowerCase();
        files.add(new FileItem(file.getAbsolutePath(), name, format));
      }
      statusLabel.setText("Добавлено файлов: " + files.size());
    }
  }

  @FXML
  private void handleRemoveFiles() {
    FileItem selected = fileListView.getSelectionModel().getSelectedItem();
    if (selected != null) {
      files.remove(selected);
      statusLabel.setText("Файл удалён. Осталось: " + files.size());
    }
  }

  @FXML
  private void handleMoveUp() {
    int index = fileListView.getSelectionModel().getSelectedIndex();
    if (index > 0) {
      FileItem item = files.remove(index);
      files.add(index - 1, item);
      fileListView.getSelectionModel().select(index - 1);
    }
  }

  @FXML
  private void handleMoveDown() {
    int index = fileListView.getSelectionModel().getSelectedIndex();
    if (index >= 0 && index < files.size() - 1) {
      FileItem item = files.remove(index);
      files.add(index + 1, item);
      fileListView.getSelectionModel().select(index + 1);
    }
  }

  @FXML
  private void handleGenerateVolume() {
    if (files.isEmpty()) {
      showError("Ошибка", "Список файлов пуст. Добавьте хотя бы один файл.");
      return;
    }

    String volumeName = volumeNameField.getText().trim();
    if (volumeName.isEmpty()) {
      volumeName = "Том прайс-листов";
    }

    FileChooser saveDialog = new FileChooser();
    saveDialog.setTitle("Сохранить том");
    saveDialog.setInitialFileName(volumeName + ".pdf");
    saveDialog.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("PDF файлы", "*.pdf"));

    File outputFile = saveDialog.showSaveDialog(volumeNameField.getScene().getWindow());
    if (outputFile == null) {
      return;
    }

    Thread worker = new Thread(() -> generateVolume(outputFile.toPath()));
    worker.setDaemon(true);
    worker.start();
  }

  private void generateVolume(Path outputPath) {
    Platform.runLater(() -> {
      progressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
      statusLabel.setText("Формирование тома...");
    });

    try {
      processor.processVolume(List.copyOf(files), outputPath);
      Platform.runLater(() -> {
        progressBar.setProgress(1.0);
        statusLabel.setText("Том успешно сформирован: " + outputPath.getFileName());
      });
      logger.info("Том сохранён: {}", outputPath);
    } catch (Exception e) {  // <-- ИЗМЕНЕНО: было IOException
      logger.error("Ошибка формирования тома", e);
      Platform.runLater(() -> {
        progressBar.setProgress(0);
        statusLabel.setText("Ошибка формирования тома");
        showError("Ошибка формирования",
            "Не удалось сформировать том: " + e.getMessage());
      });
    }
  }

  private void showError(String title, String content) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(content);
    alert.showAndWait();
  }
}