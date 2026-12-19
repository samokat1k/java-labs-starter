package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    @TempDir
    Path tempDir;

    @Test
    void testEmptyInput() {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

        List<TaskResult<Integer>> results =
                processor.processSequentially(List.of(), x -> x * 2);

        assertTrue(results.isEmpty());
    }

    @Test
    void testSuccessfulTasks() {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

        List<TaskResult<Integer>> results =
                processor.processSequentially(List.of(1, 2, 3), x -> x * 10);

        assertEquals(3, results.size());
        assertEquals(10, results.get(0).value());
        assertEquals(20, results.get(1).value());
        assertEquals(30, results.get(2).value());
        assertTrue(results.get(0).isSuccess());
    }

    @Test
    void testTaskFailure() {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

        List<TaskResult<Integer>> results =
                processor.processSequentially(
                        List.of(1, 2, 3),
                        x -> {
                            if (x == 2) {
                                throw new IllegalArgumentException("Task error");
                            }
                            return x * 10;
                        }
                );

        assertEquals(3, results.size());
        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertTrue(results.get(2).isSuccess());
        assertEquals(10, results.get(0).value());
        assertEquals(30, results.get(2).value());
        assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
    }

    @Test
    void testConcurrentOrder() throws Exception {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch secondStarted = new CountDownLatch(1);

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            List.of(1, 2),
                            x -> {
                                if (x == 1) {
                                    secondStarted.await();
                                } else {
                                    secondStarted.countDown();
                                }
                                return x * 10;
                            },
                            executor
                    );

            assertEquals(10, results.get(0).value());
            assertEquals(20, results.get(1).value());
            assertEquals(0, results.get(0).index());
            assertEquals(1, results.get(1).index());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void testInputNotChanged() {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();
        List<Integer> inputs = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> original = new ArrayList<>(inputs);

        processor.processSequentially(inputs, x -> x * 2);

        assertEquals(original, inputs);
    }

    @Test
    void testTextFileCounter() throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.writeString(file, "Record 1\nRecord 2\n\nRecord 3");

        TextFileCounter counter = new TextFileCounter();

        assertEquals(3, counter.apply(file));
    }

    @Test
    void testMissingFile() {
        BatchProcessor<Path, Integer> processor = new BatchProcessor<>();
        TextFileCounter counter = new TextFileCounter();
        Path missing = tempDir.resolve("missing.txt");

        List<TaskResult<Integer>> results =
                processor.processSequentially(List.of(missing), counter);

        assertEquals(1, results.size());
        assertFalse(results.get(0).isSuccess());
    }

    @Test
    void testExecutorIsNotShutdownByProcessor() throws Exception {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            processor.processConcurrently(
                    List.of(1, 2, 3), x -> x * 10, executor);

            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
        }

        assertTrue(executor.isShutdown());
    }
}
