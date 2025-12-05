package lab2;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class Main {
  // Дані для генерації
  private static final String[] CITIES = {"Kyiv", "Lviv", "Odesa", "Dnipro", "Kharkiv"};
  private static final String[] FABRICS = {"Cotton", "Wool", "Silk", "Polyester", "Linen"};
  private static final String[] NAMES = {"Shirt", "Dress", "Pants", "Jacket", "Skirt", "Coat"};

  public static void main(String[] args) {
    // Параметри завдання
    int N = 10; // Кількість об'єктів для пропуску
    String skipCityCondition = "Kyiv"; // Поле А для пропуску
    int minMonths = 1; // Мін. параметр Б
    int maxMonths = 24; // Макс. параметр Б

    System.out.println("=== 1 & 2. Генерація та Gatherer ===");

    // 1. Створення стріму та 2. Використання Gatherer для пропуску N елементів
    List<ClothingItem> initialList = Stream.generate(Main::generateRandomItem)
            .gather(skipFirstNByCity(N, skipCityCondition)) // Custom Gatherer
            .limit(500) // Обмеження до 500 елементів у результуючому списку
            .toList();

    System.out.printf("Згенеровано %d елементів (після пропуску перших %d з міста %s).\n",
            initialList.size(), N, skipCityCondition);

    System.out.println("\n=== 3. Фільтрація та Групування ===");

    // Фільтрація за діапазоном місяців (Параметр Б)
    List<ClothingItem> filteredList = initialList.stream()
            .filter(item -> {
              long months = getMonthsSinceProduction(item.sewingDate());
              return months >= minMonths && months <= maxMonths;
            })
            .toList();

    // Групування за типом тканини (Поле В)
    Map<String, List<ClothingItem>> groupedByFabric = filteredList.stream()
            .collect(Collectors.groupingBy(ClothingItem::fabricType));

    System.out.println("Кількість елементів після фільтрації: " + filteredList.size());
    groupedByFabric.forEach((fabric, items) ->
            System.out.printf("Тканина: %s, Кількість: %d%n", fabric, items.size()));


    System.out.println("\n=== 4. Статистичний аналіз (Custom Collector) ===");
    if (!filteredList.isEmpty()) {
      PriceStats stats = filteredList.stream().collect(new StatisticsCollector());
      System.out.println(stats);
    } else {
      System.out.println("Список порожній, статистика неможлива.");
    }

    System.out.println("\n=== 5. Аналіз викидів (IQR) ===");
    analyzeOutliers(filteredList);
  }

  /**
   * Генерує випадковий об'єкт ClothingItem.
   */
  private static ClothingItem generateRandomItem() {
    ThreadLocalRandom rnd = ThreadLocalRandom.current();
    String name = NAMES[rnd.nextInt(NAMES.length)];
    String fabric = FABRICS[rnd.nextInt(FABRICS.length)];
    String city = CITIES[rnd.nextInt(CITIES.length)];

    // Дата від 3 років тому до сьогодні
    long minDay = LocalDate.now().minusYears(3).toEpochDay();
    long maxDay = LocalDate.now().toEpochDay();
    long randomDay = rnd.nextLong(minDay, maxDay);
    LocalDate date = LocalDate.ofEpochDay(randomDay);

    // Ціна від 100 до 5000 грн
    double price = 100 + (5000 - 100) * rnd.nextDouble();

    return new ClothingItem(name, fabric, city, date, price);
  }

  /**
   * Custom Gatherer: Пропускає перші N елементів, що мають певне місто виробництва.
   */
  private static Gatherer<ClothingItem, AtomicInteger, ClothingItem> skipFirstNByCity(int n, String city) {
    return Gatherer.ofSequential(
            AtomicInteger::new, // State initializer
            (state, element, downstream) -> {
              if (element.city().equals(city) && state.get() < n) {
                state.incrementAndGet();
                return true; // Skip element, continue stream
              }
              return downstream.push(element); // Pass element downstream
            }
    );
  }

  private static long getMonthsSinceProduction(LocalDate sewingDate) {
    return Period.between(sewingDate, LocalDate.now()).toTotalMonths();
  }

  /**
   * Метод для аналізу викидів за міжквартильним розмахом (IQR).
   */
  private static void analyzeOutliers(List<ClothingItem> list) {
    if (list.size() < 4) {
      System.out.println("Недостатньо даних для розрахунку квартилів.");
      return;
    }

    // Сортуємо ціни для знаходження квартилів
    List<Double> prices = list.stream()
            .map(ClothingItem::price)
            .sorted()
            .toList();

    double q1 = getQuartile(prices, 0.25);
    double q3 = getQuartile(prices, 0.75);
    double iqr = q3 - q1;
    double lowerBound = q1 - 1.5 * iqr;
    double upperBound = q3 + 1.5 * iqr;

    System.out.printf("Q1: %.2f, Q3: %.2f, IQR: %.2f%n", q1, q3, iqr);
    System.out.printf("Межі викидів: [%.2f; %.2f]%n", lowerBound, upperBound);

    // Групування на "data" та "outliers"
    Map<String, Long> outlierStats = list.stream()
            .collect(Collectors.partitioningBy(
                    item -> item.price() < lowerBound || item.price() > upperBound,
                    Collectors.counting()
            ))
            .entrySet().stream()
            .collect(Collectors.toMap(
                    e -> e.getKey() ? "outliers" : "data", // true = outlier
                    Map.Entry::getValue
            ));

    System.out.println("Результат: " + outlierStats);
  }

  // Допоміжний метод розрахунку процентиля
  private static double getQuartile(List<Double> sortedValues, double percentile) {
    int index = (int) Math.ceil(percentile * sortedValues.size()) - 1;
    return sortedValues.get(Math.max(0, index));
  }
}