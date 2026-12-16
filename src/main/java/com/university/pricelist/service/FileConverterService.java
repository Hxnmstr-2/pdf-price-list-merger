package com.university.pricelist.service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Сервис конвертации файлов различных форматов в PDF.
 *
 * <p>Поддерживает изображения (PNG, JPG) через нативные средства PDFBox
 * и документы Office (DOCX, XLSX) через внешний конвертер LibreOffice
 * в headless-режиме.
 *
 * @author Hxnmstr2
 */
public class FileConverterService {

  private static final Logger logger = LoggerFactory.getLogger(FileConverterService.class);
  private static final List<String> SUPPORTED_IMAGE_FORMATS = List.of("png", "jpg", "jpeg");
  private static final List<String> SUPPORTED_OFFICE_FORMATS = List.of("docx", "xlsx");

  /**
   * Конвертирует файл в PDF, если он не является PDF.
   *
   * @param inputFile исходный файл
   * @param format расширение файла
   * @param outputDir директория для временных PDF
   * @return путь к PDF-файлу (исходный, если уже PDF, либо сконвертированный)
   * @throws IOException при ошибке конвертации
   */
  public Path convertToPdf(File inputFile, String format, Path outputDir) throws IOException {
    if ("pdf".equals(format)) {
      return inputFile.toPath();
    }

    if (SUPPORTED_IMAGE_FORMATS.contains(format)) {
      return convertImageToPdf(inputFile, outputDir);
    }

    if (SUPPORTED_OFFICE_FORMATS.contains(format)) {
      return convertOfficeToPdf(inputFile, outputDir);
    }

    throw new IOException("Неподдерживаемый формат: " + format);
  }

  /**
  * Конвертирует изображение в одностраничный PDF формата A4.
  * Изображение масштабируется с сохранением пропорций, чтобы вписаться в страницу.
  */
  private Path convertImageToPdf(File imageFile, Path outputDir) throws IOException {
    BufferedImage image = ImageIO.read(imageFile);
    if (image == null) {
      throw new IOException("Не удалось прочитать изображение: " + imageFile.getName());
    }

    Path outputPath = outputDir.resolve(
        imageFile.getName().replaceAll("\\.[^.]+$", "") + ".pdf");

    // Формат страницы A4
    PDRectangle pageSize = PDRectangle.A4;
    float pageWidth = pageSize.getWidth();
    float pageHeight = pageSize.getHeight();

    // Отступы по 36 пунктов (~1.27 см) с каждой стороны
    float margin = 36;
    float availableWidth = pageWidth - 2 * margin;
    float availableHeight = pageHeight - 2 * margin;

    // Вычисляем масштаб, чтобы изображение вписалось с сохранением пропорций
    float scale = Math.min(
        availableWidth / image.getWidth(),
        availableHeight / image.getHeight());

    float scaledWidth = image.getWidth() * scale;
    float scaledHeight = image.getHeight() * scale;

    // Центрируем изображение на странице
    float x = (pageWidth - scaledWidth) / 2;
    float y = (pageHeight - scaledHeight) / 2;

    try (PDDocument document = new PDDocument()) {
      PDPage page = new PDPage(pageSize);
      document.addPage(page);

      PDImageXObject pdImage = LosslessFactory.createFromImage(document, image);

      try (PDPageContentStream contentStream =
          new PDPageContentStream(document, page)) {
        contentStream.drawImage(pdImage, x, y, scaledWidth, scaledHeight);
      }

      document.save(outputPath.toFile());
    }

    logger.info("Изображение конвертировано: {}, размер файла: {} байт",
        outputPath.getFileName(), outputPath.toFile().length());
    return outputPath;
  }

  /**
   * Конвертирует документ Office в PDF через LibreOffice headless.
   */
  private Path convertOfficeToPdf(File officeFile, Path outputDir) throws IOException {
    Path outputPath = outputDir.resolve(
        officeFile.getName().replaceAll("\\.[^.]+$", "") + ".pdf");

    ProcessBuilder processBuilder = new ProcessBuilder(
        "soffice", "--headless", "--convert-to", "pdf",
        "--outdir", outputDir.toString(),
        officeFile.getAbsolutePath());

    processBuilder.redirectErrorStream(true);
    Process process = processBuilder.start();

    try {
      int exitCode = process.waitFor();
      if (exitCode != 0) {
        throw new IOException("LibreOffice вернул код ошибки: " + exitCode);
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IOException("Конвертация прервана", e);
    }

    if (!Files.exists(outputPath)) {
      throw new IOException("Файл не создан после конвертации: " + outputPath);
    }

    logger.info("Office-документ конвертирован: {}, размер файла: {} байт", 
        outputPath.getFileName(), outputPath.toFile().length());
    return outputPath;
  }

  /**
   * Проверяет, поддерживается ли формат файла.
   *
   * @param format расширение файла
   * @return true, если формат поддерживается
   */
  public boolean isSupported(String format) {
    String lower = format.toLowerCase();
    return "pdf".equals(lower)
        || SUPPORTED_IMAGE_FORMATS.contains(lower)
        || SUPPORTED_OFFICE_FORMATS.contains(lower);
  }
}