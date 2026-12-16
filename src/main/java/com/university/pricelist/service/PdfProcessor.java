package com.university.pricelist.service;

import com.university.pricelist.model.FileItem;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Центральный компонент обработки PDF-документов для прайс-листов.
 * 
 * <p>Объединяет операции слияния файлов, формирования закладок и генерации
 * оглавления в единый интерфейс. Реализован как Singleton для обеспечения
 * целостности состояния документа и оптимизации использования ресурсов PDFBox.
 *
 * @author Hxnmstr2
 */
public final class PdfProcessor {

  private static final Logger logger = LoggerFactory.getLogger(PdfProcessor.class);
  private static PdfProcessor instance;

  private final FileConverterService converterService;
  private final PdfMergeService mergeService;
  private final OutlineService outlineService;
  private final TocService tocService;

  private PdfProcessor() {
    this.converterService = new FileConverterService();
    this.mergeService = new PdfMergeService();
    this.outlineService = new OutlineService();
    this.tocService = new TocService();
  }

  /**
   * Возвращает единственный экземпляр класса, создавая его при первом обращении.
   */
  public static synchronized PdfProcessor getInstance() {
    if (instance == null) {
      instance = new PdfProcessor();
    }
    return instance;
  }

  /**
   * Управляет формирование тома: слияние, закладки и оглавление.
   *
   * @param files список файлов для обработки
   * @param outputPath путь к итоговому PDF
   * @throws IOException при ошибке обработки
   */
  public void processVolume(List<FileItem> files, Path outputPath) throws IOException {
    Path tempDir = Files.createTempDirectory("pdf-merger-");

    try {
      List<Path> pdfPaths = new ArrayList<>();
      List<String> fileNames = new ArrayList<>();
      List<Integer> startPages = new ArrayList<>();

      int currentPageIndex = 0;

      for (FileItem file : files) {
        file.setStatus(FileItem.Status.CONVERTING);

        Path pdfPath = converterService.convertToPdf(
            new File(file.getPath()), file.getFormat(), tempDir);
        pdfPaths.add(pdfPath);
        fileNames.add(file.getName());
        startPages.add(currentPageIndex);

        int pageCount = mergeService.countPages(pdfPath);
        currentPageIndex += pageCount;

        file.setStatus(FileItem.Status.READY);
      }

      mergeService.mergeDocuments(pdfPaths, outputPath);

      outlineService.addBookmarks(outputPath, fileNames, startPages);

      tocService.insertTableOfContents(outputPath, fileNames, startPages, 1);

      logger.info("Том успешно сформирован: {}", outputPath);
    } finally {
      deleteTempDirectory(tempDir);
    }
  }

  private void deleteTempDirectory(Path tempDir) {
    try {
      Files.walk(tempDir)
          .sorted(Comparator.reverseOrder())
          .map(Path::toFile)
          .forEach(File::delete);
    } catch (IOException e) {
      logger.warn("Не удалось удалить временную директорию: {}", tempDir, e);
    }
  }
}