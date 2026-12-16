package com.university.pricelist.model;

/**
 * Модель файла в списке тома прайс-листов.
 *
 * <p>Хранит путь к файлу, его имя, формат и текущий статус обработки.
 * Используется для передачи данных между GUI и сервисным слоем.
 *
 * @author Student
 * @since 1.0
 */
public class FileItem {

  /** Статусы обработки файла. */
  public enum Status {
    PENDING,
    CONVERTING,
    READY,
    ERROR
  }

  private final String path;
  private final String name;
  private final String format;
  private Status status;

  /**
   * Создаёт элемент списка файлов.
   *
   * @param path абсолютный путь к файлу
   * @param name имя файла с расширением
   * @param format расширение файла в нижнем регистре (pdf, docx, xlsx, png, jpg)
   */
  public FileItem(String path, String name, String format) {
    this.path = path;
    this.name = name;
    this.format = format.toLowerCase();
    this.status = Status.PENDING;
  }

  public String getPath() {
    return path;
  }

  public String getName() {
    return name;
  }

  public String getFormat() {
    return format;
  }

  public Status getStatus() {
    return status;
  }

  public void setStatus(Status status) {
    this.status = status;
  }

  /**
   * Проверяет, является ли файл PDF.
   *
   * @return true, если формат pdf
   */
  public boolean isPdf() {
    return "pdf".equals(format);
  }

  @Override
  public String toString() {
    return name;
  }
}