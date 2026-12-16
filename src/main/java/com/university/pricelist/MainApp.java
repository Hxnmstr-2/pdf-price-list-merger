package com.university.pricelist;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.apache.pdfbox.pdmodel.PDDocument;

/**
 * Main application class for the PDF Price List Merger project.
 *
 * <p>Performs a smoke test of the JavaFX GUI and Apache PDFBox libraries.
 *
 * @author Student
 * @since 1.0
 */
public class MainApp extends Application {

  @Override
  public void start(Stage primaryStage) {
    try (PDDocument doc = new PDDocument()) {
      System.out.println("PDFBox 3.x работает! Страниц: " + doc.getNumberOfPages());
    } catch (Exception e) {
      e.printStackTrace();
    }

    Label label = new Label("PDF Price List Merger — GUI работает!");
    StackPane root = new StackPane(label);
    Scene scene = new Scene(root, 400, 200);

    primaryStage.setTitle("PDF Price List Merger");
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  /**
   * Application entry point.
   *
   * @param args command line arguments
   */
  public static void main(String[] args) {
    launch(args);
  }
}