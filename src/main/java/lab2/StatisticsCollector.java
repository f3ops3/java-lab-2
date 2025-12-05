package lab2;

import java.util.Collections;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

/**
 * Кастомний Collector для збору статистики цін.
 */
public class StatisticsCollector implements Collector<ClothingItem, PriceStats, PriceStats> {

  @Override
  public Supplier<PriceStats> supplier() {
    return PriceStats::new;
  }

  @Override
  public BiConsumer<PriceStats, ClothingItem> accumulator() {
    return (stats, item) -> {
      double price = item.price();
      stats.min = Math.min(stats.min, price);
      stats.max = Math.max(stats.max, price);
      stats.sum += price;
      stats.sumSq += price * price;
      stats.count++;
    };
  }

  @Override
  public BinaryOperator<PriceStats> combiner() {
    return (s1, s2) -> {
      s1.min = Math.min(s1.min, s2.min);
      s1.max = Math.max(s1.max, s2.max);
      s1.sum += s2.sum;
      s1.sumSq += s2.sumSq;
      s1.count += s2.count;
      return s1;
    };
  }

  @Override
  public Function<PriceStats, PriceStats> finisher() {
    return Function.identity();
  }

  @Override
  public Set<Characteristics> characteristics() {
    return Collections.emptySet();
  }
}