package edu.course.lab08;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Stream;

public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {

        List<TaskResult<R>> results = new ArrayList<>();

        for (int i = 0; i < inputs.size(); i++) {
            try {
                R value = function.apply(inputs.get(i));
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                results.add(TaskResult.failure(i, e));
            }
        }

        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {

        List<Future<R>> futures = new ArrayList<>();

        for (T input : inputs) {
            futures.add(executor.submit(() -> function.apply(input)));
        }

        List<TaskResult<R>> results = new ArrayList<>();

        for (int i = 0; i < futures.size(); i++) {
            try {
                R value = futures.get(i).get();
                results.add(TaskResult.success(i, value));
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();

                Exception error = cause instanceof Exception
                        ? (Exception) cause
                        : new RuntimeException(cause);

                results.add(TaskResult.failure(i, error));
            }
        }

        return results;
    }
}

class TextFileCounter implements TaskFunction<Path, Integer> {

    @Override
    public Integer apply(Path file) throws IOException {
        try (Stream<String> lines = Files.lines(file)) {
            return (int) lines
                    .filter(line -> !line.isBlank())
                    .count();
        }
    }
}
