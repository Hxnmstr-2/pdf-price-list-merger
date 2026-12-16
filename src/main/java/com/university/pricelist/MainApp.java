package com.university.pricelist;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Точка входа в приложение PDF Price List Merger.
 *
 * <p>Загружает FXML-разметку главного окна, создаёт сцену и отображает
 * первичную сцену {@link Stage}.
 *
 * @author Hxnmstr2
 */
public class MainApp extends Application {

  private static final Logger logger = LoggerFactory.getLogger(MainApp.class);

  @Override
  public void start(Stage primaryStage) {
    try {
      FXMLLoader loader = new FXMLLoader(
          getClass().getResource("/com/university/pricelist/main.fxml"));
      Parent root = loader.load();

      Scene scene = new Scene(root, 900, 600);

      primaryStage.setTitle("PDF Price List Merger");
      primaryStage.setScene(scene);
      primaryStage.setMinWidth(700);
      primaryStage.setMinHeight(500);
      primaryStage.show();

      logger.info("Приложение запущено");
    } catch (IOException e) {
      logger.error("Не удалось загрузить главный интерфейс", e);
      throw new RuntimeException(e);
    }
  }

  /**
   * Точка входа в приложение.
   *
   * @param args аргументы командной строки
   */
  public static void main(String[] args) {
    launch(args);
  }
}