package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BoxTest {

    @Test
    void stringBoxReturnsStringWithoutCast() {
        Box<String> box = new Box<>("hello");
        String value = box.get();
        assertEquals("hello", value);

        box.set("world");
        assertEquals("world", box.get());

        // Не компилируется (оставлено только в комментарии):
        // box.set(42); // int нельзя передать в Box<String>
    }

    @Test
    void integerBoxReturnsIntegerWithoutCast() {
        Box<Integer> box = new Box<>(10);
        int value = box.get();
        assertEquals(10, value);

        box.set(20);
        assertEquals(20, box.get());

        // Не компилируется (оставлено только в комментарии):
        // box.set("text"); // String нельзя передать в Box<Integer>
    }
}

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushMakesStackNonEmpty() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        assertFalse(stack.isEmpty());
        assertEquals(1, stack.size());
    }

    @Test
    void pushRejectsNull() {
        Stack<String> stack = new Stack<>();
        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertTrue(stack.isEmpty());
    }

    @Test
    void peekReturnsLastPushedWithoutRemoving() {
        Stack<Integer> stack = new Stack<>();
        stack.push(1);
        stack.push(2);
        assertEquals(2, stack.peek());
        assertEquals(2, stack.size());
    }

    @Test
    void peekOnEmptyThrows() {
        Stack<String> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, stack::peek);
    }

    @Test
    void popReturnsElementsInReverseOrder() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.push("b");
        stack.push("c");
        assertEquals("c", stack.pop());
        assertEquals("b", stack.pop());
        assertEquals("a", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void popOnEmptyThrows() {
        Stack<String> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, stack::pop);
    }

    @Test
    void popAfterEmptyingThrows() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.pop();
        assertThrows(NoSuchElementException.class, stack::pop);
    }
}

class TaskAnalyticsTest {

    private final List<ProjectTask> tasks = List.of(
            new ProjectTask(3, "C", TaskStatus.DONE, "backend", 5),
            new ProjectTask(1, "A", TaskStatus.TODO, "frontend", 8),
            new ProjectTask(2, "B", TaskStatus.TODO, "backend", 5),
            new ProjectTask(4, "D", TaskStatus.IN_PROGRESS, "docs", 1));

    @Test
    void countsByStatus() {
        Map<TaskStatus, Integer> counts = TaskAnalytics.countByStatus(tasks);
        assertEquals(2, counts.get(TaskStatus.TODO));
        assertEquals(1, counts.get(TaskStatus.DONE));
        assertEquals(1, counts.get(TaskStatus.IN_PROGRESS));
    }

    @Test
    void countsOfEmptyListIsEmpty() {
        assertTrue(TaskAnalytics.countByStatus(List.of()).isEmpty());
    }

    @Test
    void uniqueCategoriesRemovesDuplicates() {
        Set<String> categories = TaskAnalytics.uniqueCategories(tasks);
        assertEquals(3, categories.size());
        assertEquals(List.of("backend", "frontend", "docs"), List.copyOf(categories));
    }

    @Test
    void sortsByEffortThenId() {
        List<ProjectTask> sorted = TaskAnalytics.sortedByEffortAndId(tasks);
        assertEquals(List.of(4, 2, 3, 1), sorted.stream().map(ProjectTask::id).toList());
    }

    @Test
    void sortDoesNotChangeOriginal() {
        List<ProjectTask> sorted = TaskAnalytics.sortedByEffortAndId(tasks);
        assertNotSame(tasks, sorted);
        assertEquals(3, tasks.get(0).id());
    }
}