package ru.teamnightmare.concurrent;

import org.junit.jupiter.api.Test;
import ru.teamnightmare.db.Order;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OccurrenceCounterTest {
    private static final OffsetDateTime DATE = OffsetDateTime.parse("2026-12-01T10:00:00Z");

    @Test
    void shouldCountByOneSelectedField() {
        List<Order> orders = List.of(
                order(1, "A-1", "NEW", 100),
                order(2, "A-1", "PAID", 200),
                order(3, "B-1", "NEW", 100));

        Map<OccurrenceCounter.OccurrenceKey, Long> result = OccurrenceCounter.count(
                orders, Set.of(OccurrenceCounter.Field.ORDER_NUMBER), 2);

        assertEquals(2L, result.get(new OccurrenceCounter.OccurrenceKey("A-1", null, null)));
        assertEquals(1L, result.get(new OccurrenceCounter.OccurrenceKey("B-1", null, null)));
    }

    @Test
    void shouldRequireAllSelectedFieldsToMatch() {
        List<Order> orders = List.of(
                order(1, "A-1", "NEW", 100),
                order(2, "A-1", "NEW", 100),
                order(3, "A-1", "PAID", 100));

        Map<OccurrenceCounter.OccurrenceKey, Long> result = OccurrenceCounter.count(
                orders, Set.of(OccurrenceCounter.Field.ORDER_NUMBER,
                        OccurrenceCounter.Field.STATUS_CODE), 3);

        assertEquals(2L, result.get(new OccurrenceCounter.OccurrenceKey("A-1", "NEW", null)));
        assertEquals(1L, result.get(new OccurrenceCounter.OccurrenceKey("A-1", "PAID", null)));
    }

    @Test
    void shouldReturnOnlyDuplicateGroupsWhenRequested() {
        List<Order> orders = List.of(
                order(1, "A-1", "NEW", 100),
                order(2, "A-1", "NEW", 100),
                order(3, "B-1", "PAID", 200));

        Map<OccurrenceCounter.OccurrenceKey, Long> result = OccurrenceCounter.countDuplicates(
                orders, Set.of(OccurrenceCounter.Field.STATUS_CODE), 2);

        assertEquals(Map.of(new OccurrenceCounter.OccurrenceKey(null, "NEW", null), 2L), result);
    }

    @Test
    void shouldRejectEmptySelectionAndInvalidThreadCount() {
        assertThrows(IllegalArgumentException.class,
                () -> OccurrenceCounter.count(List.of(), Set.of(), 1));
        assertThrows(IllegalArgumentException.class,
                () -> OccurrenceCounter.count(List.of(order(1, "A", "NEW", 1)),
                        Set.of(OccurrenceCounter.Field.ORDER_NUMBER), 0));
    }

    private static Order order(long id, String number, String status, long amount) {
        return new Order(id, number, status, amount, null, DATE, DATE);
    }
}
