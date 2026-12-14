package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

final class Box<T> {
    private T value;

    Box(T value) {
        this.value = value;
    }

    T get() {
        return value;
    }

    void set(T value) {
        this.value = value;
    }
}

final class Stack<T> {
    private final List<T> items = new ArrayList<>();

    void push(T value) {
        Objects.requireNonNull(value, "value must not be null");
        items.add(value);
    }

    T pop() {
        if (items.isEmpty()) {
            throw new NoSuchElementException("stack is empty");
        }
        return items.remove(items.size() - 1);
    }

    T peek() {
        if (items.isEmpty()) {
            throw new NoSuchElementException("stack is empty");
        }
        return items.get(items.size() - 1);
    }

    int size() {
        return items.size();
    }

    boolean isEmpty() {
        return items.isEmpty();
    }
}

enum TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE
}

record ProjectTask(int id, String title, TaskStatus status, String category, int effort) {
}

final class TaskAnalytics {

    private TaskAnalytics() {
    }

    static Map<TaskStatus, Integer> countByStatus(List<ProjectTask> tasks) {
        Map<TaskStatus, Integer> counts = new HashMap<>();
        for (ProjectTask task : tasks) {
            counts.put(task.status(), counts.getOrDefault(task.status(), 0) + 1);
        }
        return counts;
    }

    static Set<String> uniqueCategories(List<ProjectTask> tasks) {
        Set<String> categories = new LinkedHashSet<>();
        for (ProjectTask task : tasks) {
            categories.add(task.category());
        }
        return categories;
    }

    static List<ProjectTask> sortedByEffortAndId(List<ProjectTask> tasks) {
        List<ProjectTask> copy = new ArrayList<>(tasks);
        copy.sort(Comparator.comparingInt(ProjectTask::effort)
                .thenComparingInt(ProjectTask::id));
        return copy;
    }
}