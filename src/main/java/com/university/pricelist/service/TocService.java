package com.university.pricelist.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageTree;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionGoTo;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageFitWidthDestination;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Сервис генерации оглавления (Table of Contents).
 *
 * <p>Вставляет страницу оглавления в начало документа.
 * Каждая строка содержит кликабельную ссылку ({@link PDActionGoTo}),
 * ведущую на соответствующую страницу.
 *
 * @author Student
 * @since 1.0
 */
public class TocService {

  private static final Logger logger = LoggerFactory.getLogger(TocService.class);
  private static final float MARGIN = 50;
  private static final float LINE_HEIGHT = 20;
  private static final float TITLE_Y_OFFSET = 40;

  /**
   * Вставляет страницу оглавления в начало PDF.
   *
   * @param pdfFile путь к PDF-файлу
   * @param fileNames имена файлов
   * @param startPages индексы страниц (0-based) до вставки оглавления
   * @param pageOffset сдвиг номеров страниц (1, т.к. оглавление занимает 1 страницу)
   * @throws IOException при ошибке
   */
  public void insertTableOfContents(
      Path pdfFile, List<String> fileNames, List<Integer> startPages, int pageOffset)
      throws IOException {
    try (PDDocument document = Loader.loadPDF(pdfFile.toFile())) {
      PDPage tocPage = new PDPage(PDRectangle.A4);

      // В PDFBox 3.x нет insertAt/add(int, PDPage). Вставляем перед первой страницей.
      PDPageTree pages = document.getPages();
      PDPage firstPage = pages.get(0);
      pages.insertBefore(tocPage, firstPage);

      // Загружаем шрифт с поддержкой кириллицы (DejaVu Sans из ресурсов)
      PDType0Font font;
      try (InputStream fontStream = getClass().getResourceAsStream("/fonts/DejaVuSans.ttf")) {
        if (fontStream == null) {
          throw new IOException("Шрифт DejaVuSans.ttf не найден в ресурсах");
        }
        font = PDType0Font.load(document, fontStream);
      }

      PDType0Font fontBold;
      try (InputStream fontStream =
          getClass().getResourceAsStream("/fonts/DejaVuSans-Bold.ttf")) {
        if (fontStream == null) {
          throw new IOException("Шрифт DejaVuSans-Bold.ttf не найден в ресурсах");
        }
        fontBold = PDType0Font.load(document, fontStream);
      }

      try (PDPageContentStream cs = new PDPageContentStream(document, tocPage)) {
        float y = tocPage.getMediaBox().getHeight() - MARGIN - TITLE_Y_OFFSET;

        cs.beginText();
        cs.setFont(fontBold, 16);
        cs.newLineAtOffset(MARGIN, y);
        cs.showText("Оглавление");
        cs.endText();

        y -= LINE_HEIGHT * 2;
        cs.setFont(font, 12);

        for (int i = 0; i < fileNames.size(); i++) {
          if (y < MARGIN) {
            break;
          }

          String fileName = fileNames.get(i);
          int visiblePageNumber = startPages.get(i) + 1 + pageOffset;

          cs.beginText();
          cs.newLineAtOffset(MARGIN, y);
          cs.showText(fileName);
          cs.endText();

          cs.beginText();
          float pageNumberX = tocPage.getMediaBox().getWidth() - MARGIN - 20;
          cs.newLineAtOffset(pageNumberX, y);
          cs.showText(String.valueOf(visiblePageNumber));
          cs.endText();

          PDPageDestination dest = new PDPageFitWidthDestination();
          dest.setPage(pages.get(startPages.get(i) + 1));

          PDAnnotationLink link = new PDAnnotationLink();
          link.setRectangle(
              new PDRectangle(
                  MARGIN, y - 5,
                  tocPage.getMediaBox().getWidth() - 2 * MARGIN,
                  LINE_HEIGHT));
          PDActionGoTo action = new PDActionGoTo();
          action.setDestination(dest);
          link.setAction(action);
          tocPage.getAnnotations().add(link);

          y -= LINE_HEIGHT;
        }
      }

      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      document.save(baos);
      Files.write(pdfFile, baos.toByteArray());
      logger.info("Оглавление добавлено. Записей: {}", fileNames.size());
    }
  }
}