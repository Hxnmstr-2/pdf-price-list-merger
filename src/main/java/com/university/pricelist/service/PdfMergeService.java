package com.university.pricelist.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Сервис слияния нескольких PDF-документов в один.
 *
 * <p>Использует {@link PDFMergerUtility} из Apache PDFBox для последовательного
 * объединения страниц всех входных документов в выходной файл.
 *
 * @author Hxnmstr2
 */
public class PdfMergeService {

  private static final Logger logger = LoggerFactory.getLogger(PdfMergeService.class);

  /**
   * Сливает список PDF-файлов в один документ.
   *
   * @param pdfFiles пути к PDF-файлам в порядке слияния
   * @param outputPath путь к итоговому файлу
   * @return количество страниц в итоговом документе
   * @throws IOException при ошибке слияния
   */
  public int mergeDocuments(List<Path> pdfFiles, Path outputPath) throws IOException {
    PDFMergerUtility merger = new PDFMergerUtility();
    merger.setDestinationFileName(outputPath.toString());

    for (Path pdfFile : pdfFiles) {
      merger.addSource(pdfFile.toFile());
    }

    merger.mergeDocuments(null);

    int pageCount = countPages(outputPath);
    logger.info("Слияние завершено. Страниц: {}", pageCount);
    return pageCount;
  }

  /**
   * Подсчитывает количество страниц в PDF-файле.
   *
   * @param pdfFile путь к PDF-файлу
   * @return количество страниц
   * @throws IOException при ошибке чтения
   */
  public int countPages(Path pdfFile) throws IOException {
    try (PDDocument document = Loader.loadPDF(pdfFile.toFile())) {
      return document.getNumberOfPages();
    }
  }
}