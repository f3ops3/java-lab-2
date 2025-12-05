package lab2;

import java.time.LocalDate;

/**
 * Клас (Record), що описує предмет одягу згідно з варіантом.
 *
 * @param name          Назва одягу.
 * @param fabricType    Тип тканини (Поле В).
 * @param city          Місто виробництва (Поле А).
 * @param sewingDate    Дата пошиття.
 * @param price         Ціна в грн (Поле Г).
 */
public record ClothingItem(
        String name,
        String fabricType,
        String city,
        LocalDate sewingDate,
        double price
) {
  @Override
  public String toString() {
    return String.format("%-15s | %-10s | %-10s | %s | %.2f грн",
            name, fabricType, city, sewingDate, price);
  }
}