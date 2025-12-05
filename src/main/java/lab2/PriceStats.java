package lab2;

/**
 * Клас для зберігання результатів статистичного аналізу.
 */
class PriceStats {
  double min = Double.MAX_VALUE;
  double max = Double.MIN_VALUE;
  double sum = 0;
  double sumSq = 0; // Сума квадратів для розрахунку відхилення
  long count = 0;

  public double getAverage() {
    return count == 0 ? 0 : sum / count;
  }

  public double getStdDev() {
    if (count <= 1) return 0;
    double variance = (sumSq - (sum * sum) / count) / (count - 1);
    return Math.sqrt(variance);
  }

  @Override
  public String toString() {
    return String.format(
            "Min: %.2f, Max: %.2f, Avg: %.2f, StdDev: %.2f",
            min, max, getAverage(), getStdDev()
    );
  }
}
