package com.example.jobconnect.dto.request;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class JobSearchCriteriaTest {

    private static JobSearchCriteria valid(int page, int size) {
        return JobSearchCriteria.of(null, null, null, null, page, size, "id", "asc");
    }

    // ---------- normalization and defaults ----------

    @Test
    void shouldTrimTextFilters_AndTreatBlankAsNull() {
        JobSearchCriteria c = JobSearchCriteria.of("  Java  ", "   ", null, null, 0, 10, null, null);

        assertEquals("Java", c.title());
        assertNull(c.location());
    }

    @Test
    void shouldDefaultToIdAscending_WhenSortNotGiven() {
        JobSearchCriteria c = JobSearchCriteria.of(null, null, null, null, 0, 10, "", " ");

        assertEquals("id", c.sortBy());
        assertEquals(Sort.Direction.ASC, c.direction());
    }

    @Test
    void shouldAcceptSortParamsInAnyCase() {
        JobSearchCriteria c = JobSearchCriteria.of(null, null, null, null, 0, 10, " Salary ", "DESC");

        assertEquals("salary", c.sortBy());
        assertEquals(Sort.Direction.DESC, c.direction());
    }

    @Test
    void toPageable_ShouldCarryPageSizeAndSort() {
        Pageable pageable = JobSearchCriteria.of(null, null, null, null, 2, 5, "title", "desc").toPageable();

        assertEquals(2, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
        assertEquals(Sort.Direction.DESC, pageable.getSort().getOrderFor("title").getDirection());
    }

    @Test
    void shouldAcceptEqualMinAndMaxSalary() {
        assertDoesNotThrow(() -> JobSearchCriteria.of(null, null,
                new BigDecimal("5000"), new BigDecimal("5000"), 0, 10, "id", "asc"));
    }

    // ---------- rejections (messages are part of the API's 400 response) ----------

    @Test
    void shouldRejectNegativePage() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> valid(-1, 10));
        assertEquals("Page must be zero or greater", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 101})
    void shouldRejectInvalidPageSize(int size) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> valid(0, size));
        assertEquals("Page size must be between 1 and 100", ex.getMessage());
    }

    @Test
    void shouldRejectNegativeMinSalary() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> JobSearchCriteria.of(null, null, new BigDecimal("-1"), null, 0, 10, "id", "asc"));
        assertEquals("Minimum salary cannot be negative", ex.getMessage());
    }

    @Test
    void shouldRejectNegativeMaxSalary() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> JobSearchCriteria.of(null, null, null, new BigDecimal("-1"), 0, 10, "id", "asc"));
        assertEquals("Maximum salary cannot be negative", ex.getMessage());
    }

    @Test
    void shouldRejectMinSalaryGreaterThanMax() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> JobSearchCriteria.of(null, null, new BigDecimal("9000"), new BigDecimal("1000"),
                        0, 10, "id", "asc"));
        assertEquals("Minimum salary cannot exceed maximum salary", ex.getMessage());
    }

    @Test
    void shouldRejectUnknownSortField() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> JobSearchCriteria.of(null, null, null, null, 0, 10, "password", "asc"));
        assertEquals("sortBy must be one of: id, title, location, salary", ex.getMessage());
    }

    @Test
    void shouldRejectInvalidDirection() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> JobSearchCriteria.of(null, null, null, null, 0, 10, "id", "sideways"));
        assertEquals("Direction must be asc or desc", ex.getMessage());
    }
}
