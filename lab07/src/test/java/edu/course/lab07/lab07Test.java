package edu.course.lab07;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.course.lab07.DataAnalytics.Task;
import edu.course.lab07.DataAnalytics.TaskStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DataAnalyticsTest {

    private final Task tests = new Task("Write tests", TaskStatus.TODO, "  Testing ", 5);
    private final Task bug = new Task("Fix bug", TaskStatus.DONE, "backend", 8);
    private final Task api = new Task("Add API", TaskStatus.TODO, "Backend", 5);
    private final Task docs = new Task("Docs", TaskStatus.IN_PROGRESS, "docs", 2);

    private final List<Task> tasks = List.of(tests, bug, api, docs);

    @Test
    void preparesWordsWithoutChangingSource() {
        List<String> source = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> copy = new ArrayList<>(source);

        List<String> result = DataAnalytics.prepareWords(source);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(copy, source);
    }

    @Test
    void handlesEmptyList() {
        List<Task> empty = List.of();

        assertTrue(DataAnalytics.filterByStatus(empty, TaskStatus.TODO).isEmpty());
        assertTrue(DataAnalytics.sortedCategories(empty).isEmpty());
        assertTrue(DataAnalytics.countByCategory(empty).isEmpty());
        assertTrue(DataAnalytics.findMaxEffort(empty).isEmpty());
        assertTrue(DataAnalytics.sortByEffortAndTitle(empty).isEmpty());
    }

    @Test
    void handlesSingleElement() {
        List<Task> single = List.of(tests);

        assertEquals(single, DataAnalytics.filterByStatus(single, TaskStatus.TODO));
        assertEquals(List.of("testing"), DataAnalytics.sortedCategories(single));
        assertEquals(Map.of("testing", 1L), DataAnalytics.countByCategory(single));
        assertEquals(Optional.of(tests), DataAnalytics.findMaxEffort(single));
        assertEquals(single, DataAnalytics.sortByEffortAndTitle(single));
    }

    @Test
    void filtersByStatusAndKeepsOrder() {
        assertEquals(List.of(tests, api),
                DataAnalytics.filterByStatus(tasks, TaskStatus.TODO));
        assertEquals(List.of(bug),
                DataAnalytics.filterByStatus(tasks, TaskStatus.DONE));
    }

    @Test
    void returnsEmptyListWhenStatusIsAbsent() {
        assertTrue(DataAnalytics.filterByStatus(List.of(tests), TaskStatus.DONE).isEmpty());
    }

    @Test
    void returnsSortedNormalizedCategories() {
        assertEquals(List.of("backend", "docs", "testing"),
                DataAnalytics.sortedCategories(tasks));
    }

    @Test
    void countsTasksInSeveralGroups() {
        Map<String, Long> result = DataAnalytics.countByCategory(tasks);

        assertEquals(Map.of("backend", 2L, "docs", 1L, "testing", 1L), result);
        assertEquals(List.of("backend", "docs", "testing"),
                List.copyOf(result.keySet()));
    }

    @Test
    void findsTaskWithMaxEffort() {
        assertEquals(Optional.of(bug), DataAnalytics.findMaxEffort(tasks));
    }

    @Test
    void sortsByTitleWhenEffortIsEqual() {
        assertEquals(List.of(bug, api, tests, docs),
                DataAnalytics.sortByEffortAndTitle(tasks));
    }

    @Test
    void doesNotChangeInputList() {
        List<Task> source = new ArrayList<>(tasks);
        List<Task> copy = new ArrayList<>(source);

        DataAnalytics.filterByStatus(source, TaskStatus.TODO);
        DataAnalytics.sortedCategories(source);
        DataAnalytics.countByCategory(source);
        DataAnalytics.findMaxEffort(source);
        DataAnalytics.sortByEffortAndTitle(source);

        assertEquals(copy, source);
    }
}