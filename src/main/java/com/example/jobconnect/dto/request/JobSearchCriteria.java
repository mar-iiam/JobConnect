package com.example.jobconnect.dto.request;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Validated, normalized job search parameters.
 *
 * Its only job is turning raw query parameters into a search the service can run.
 * An instance can only exist if every value is valid; invalid input throws
 * IllegalArgumentException, which GlobalExceptionHandler returns as 400 (VALIDATION_004).
 *
 * @param title     title filter, trimmed; null means "any"
 * @param location  location filter, trimmed; null means "any"
 * @param minSalary minimum salary, null means no lower bound
 * @param maxSalary maximum salary, null means no upper bound
 * @param page      zero-based page number
 * @param size      page size (1-100)
 * @param sortBy    one of {@link #ALLOWED_SORT_FIELDS}
 * @param direction sort direction
 */
public record JobSearchCriteria(
        String title,
        String location,
        BigDecimal minSalary,
        BigDecimal maxSalary,
        int page,
        int size,
        String sortBy,
        Sort.Direction direction) {

    /** To allow a new sort field, add it here; the error message follows automatically. */
    public static final List<String> ALLOWED_SORT_FIELDS = List.of("id", "title", "location", "salary");
    public static final int MAX_PAGE_SIZE = 100;

    private static final String DEFAULT_SORT_FIELD = "id";

    public JobSearchCriteria {
        if (page < 0) {
            throw new IllegalArgumentException("Page must be zero or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (minSalary != null && minSalary.signum() < 0) {
            throw new IllegalArgumentException("Minimum salary cannot be negative");
        }
        if (maxSalary != null && maxSalary.signum() < 0) {
            throw new IllegalArgumentException("Maximum salary cannot be negative");
        }
        if (minSalary != null && maxSalary != null && minSalary.compareTo(maxSalary) > 0) {
            throw new IllegalArgumentException("Minimum salary cannot exceed maximum salary");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "sortBy must be one of: " + String.join(", ", ALLOWED_SORT_FIELDS));
        }
        if (direction == null) {
            throw new IllegalArgumentException("Direction must be asc or desc");
        }
    }

    /**
     * Builds criteria from raw query parameters: trims text filters (blank -> null),
     * defaults sorting to "id asc", and accepts sortBy/direction in any case.
     */
    public static JobSearchCriteria of(String title,
                                       String location,
                                       BigDecimal minSalary,
                                       BigDecimal maxSalary,
                                       int page,
                                       int size,
                                       String sortBy,
                                       String direction) {
        return new JobSearchCriteria(
                normalize(title),
                normalize(location),
                minSalary,
                maxSalary,
                page,
                size,
                parseSortField(sortBy),
                parseDirection(direction)
        );
    }

    public Pageable toPageable() {
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }

    // ---------- parsing helpers ----------

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String parseSortField(String sortBy) {
        String field = normalize(sortBy);
        return field == null ? DEFAULT_SORT_FIELD : field.toLowerCase(Locale.ROOT);
    }

    private static Sort.Direction parseDirection(String direction) {
        String value = normalize(direction);
        if (value == null) {
            return Sort.Direction.ASC;
        }
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "asc" -> Sort.Direction.ASC;
            case "desc" -> Sort.Direction.DESC;
            default -> throw new IllegalArgumentException("Direction must be asc or desc");
        };
    }
}
