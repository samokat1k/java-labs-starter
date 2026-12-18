package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class DataAnalytics {

    public enum TaskStatus {
        TODO,
        IN_PROGRESS,
        DONE
    }

    public record Task(String title, TaskStatus status, String category, int effort) {
        public Task {
            Objects.requireNonNull(title, "title");
            Objects.requireNonNull(status, "status");
            Objects.requireNonNull(category, "category");
            if (effort < 0) {
                throw new IllegalArgumentException("effort must not be negative");
            }
        }
    }

    private DataAnalytics() {
    }

    // Подготовительная часть
    public static List<String> prepareWords(List<String> words) {
        return words.stream()
                .filter(word -> !word.isEmpty())
                .map(word -> word.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }

    // 1. Фильтр по статусу
    public static List<Task> filterByStatus(List<Task> tasks, TaskStatus status) {
        return tasks.stream()
                .filter(task -> task.status() == status)
                .toList();
    }

    // 2. Уникальные нормализованные категории по алфавиту
    public static List<String> sortedCategories(List<Task> tasks) {
        return tasks.stream()
                .map(Task::category)
                .map(DataAnalytics::normalize)
                .distinct()
                .sorted()
                .toList();
    }

    // 3. Количество задач по категориям (TreeMap фиксирует порядок ключей)
    public static Map<String, Long> countByCategory(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        task -> normalize(task.category()),
                        TreeMap::new,
                        Collectors.counting()));
    }

    // 4. Задача с максимальной трудоемкостью
    public static Optional<Task> findMaxEffort(List<Task> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(Task::effort));
    }

    // 5. Сначала по трудоемкости (по убыванию), затем по названию
    public static List<Task> sortByEffortAndTitle(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparingInt(Task::effort)
                        .reversed()
                        .thenComparing(Task::title))
                .toList();
    }

    private static String normalize(String category) {
        return category.strip().toLowerCase(Locale.ROOT);
    }
}