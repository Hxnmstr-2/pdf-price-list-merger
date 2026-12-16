package com.university.pricelist.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPageTree;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageFitWidthDestination;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Сервис добавления закладок в PDF-документ.
 *
 * <p>Для каждого исходного файла создаёт элемент {@link PDOutlineItem},
 * привязанный к соответствующей странице через {@link PDPageFitWidthDestination}.
 *
 * @author Hxnmstr2
 */
public class OutlineService {

  private static final Logger logger = LoggerFactory.getLogger(OutlineService.class);

  /**
   * Добавляет закладки в PDF-документ.
   *
   * @param pdfFile путь к PDF-файлу
   * @param fileNames имена исходных файлов (в порядке следования)
   * @param startPages индексы страниц (0-based), с которых начинается каждый файл
   * @throws IOException при ошибке записи
   */
  public void addBookmarks(Path pdfFile, List<String> fileNames, List<Integer> startPages)
      throws IOException {
    try (PDDocument document = Loader.loadPDF(pdfFile.toFile())) {
      PDDocumentOutline outline = document.getDocumentCatalog().getDocumentOutline();
      if (outline == null) {
        outline = new PDDocumentOutline();
        document.getDocumentCatalog().setDocumentOutline(outline);
      }

      PDPageTree pages = document.getPages();
      int totalPages = document.getNumberOfPages();

      for (int i = 0; i < fileNames.size(); i++) {
        int pageIndex = startPages.get(i);
        if (pageIndex < 0 || pageIndex >= totalPages) {
          continue;
        }

        PDOutlineItem bookmark = new PDOutlineItem();
        bookmark.setTitle(fileNames.get(i));

        PDPageDestination dest = new PDPageFitWidthDestination();
        dest.setPage(pages.get(pageIndex));
        bookmark.setDestination(dest);

        outline.addLast(bookmark);
      }

      outline.openNode();
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      document.save(baos);
      Files.write(pdfFile, baos.toByteArray());
      logger.info("Добавлено закладок: {}", fileNames.size());
    }
  }
}