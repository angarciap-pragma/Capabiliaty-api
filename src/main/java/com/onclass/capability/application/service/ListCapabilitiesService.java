package com.onclass.capability.application.service;

import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.model.CapabilityListItem;
import com.onclass.capability.domain.model.CapabilityPage;
import com.onclass.capability.domain.model.TechnologySummary;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.domain.port.TechnologyQueryPort;
import com.onclass.capability.domain.usecase.ListCapabilitiesUseCase;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class ListCapabilitiesService implements ListCapabilitiesUseCase {

    private static final String SORT_BY_NAME = "name";
    private static final String SORT_BY_TECHNOLOGY_COUNT = "technologyCount";
    private static final String SORT_ASC = "asc";
    private static final String SORT_DESC = "desc";

    private final CapabilityRepositoryPort capabilityRepositoryPort;
    private final TechnologyQueryPort technologyQueryPort;

    @Override
    public Mono<CapabilityPage> listCapabilities(int page, int size, String sortBy, String direction) {
        validatePageParams(page, size);
        String normalizedSortBy = normalizeSortBy(sortBy);
        String normalizedDirection = normalizeDirection(direction);

        return capabilityRepositoryPort.findAll()
                .collectList()
                .flatMap(allCapabilities -> {
                    List<Capability> ordered = sortCapabilities(allCapabilities, normalizedSortBy, normalizedDirection);
                    int fromIndex = Math.min(page * size, ordered.size());
                    int toIndex = Math.min(fromIndex + size, ordered.size());
                    List<Capability> pageContent = ordered.subList(fromIndex, toIndex);
                    List<Long> technologyIds = pageContent.stream()
                            .flatMap(capability -> capability.getTechnologyIds().stream())
                            .distinct()
                            .toList();

                    return technologyQueryPort.findByIds(technologyIds)
                            .defaultIfEmpty(List.of())
                            .map(technologies -> toPage(pageContent, page, size, ordered.size(), normalizedSortBy, normalizedDirection, technologies));
                });
    }

    private CapabilityPage toPage(
            List<Capability> pageContent,
            int page,
            int size,
            int totalElements,
            String sortBy,
            String direction,
            List<TechnologySummary> technologies
    ) {
        Map<Long, TechnologySummary> technologiesById = technologies.stream()
                .collect(Collectors.toMap(TechnologySummary::id, Function.identity(), (left, right) -> left));

        List<CapabilityListItem> content = pageContent.stream()
                .map(capability -> new CapabilityListItem(
                        capability.getId(),
                        capability.getName(),
                        capability.getDescription(),
                        capability.getTechnologyIds().stream()
                                .map(id -> technologiesById.getOrDefault(id, new TechnologySummary(id, "Unknown")))
                                .toList()
                ))
                .toList();

        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new CapabilityPage(content, page, size, totalElements, totalPages, sortBy, direction);
    }

    private void validatePageParams(int page, int size) {
        if (page < 0) {
            throw new ValidationException("Page must be greater than or equal to 0");
        }
        if (size <= 0) {
            throw new ValidationException("Size must be greater than 0");
        }
    }

    private String normalizeSortBy(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return SORT_BY_NAME;
        }
        String value = sortBy.trim();
        if (!SORT_BY_NAME.equals(value) && !SORT_BY_TECHNOLOGY_COUNT.equals(value)) {
            throw new ValidationException("SortBy must be 'name' or 'technologyCount'");
        }
        return value;
    }

    private String normalizeDirection(String direction) {
        if (direction == null || direction.isBlank()) {
            return SORT_ASC;
        }
        String value = direction.trim().toLowerCase();
        if (!SORT_ASC.equals(value) && !SORT_DESC.equals(value)) {
            throw new ValidationException("Direction must be 'asc' or 'desc'");
        }
        return value;
    }

    private List<Capability> sortCapabilities(List<Capability> capabilities, String sortBy, String direction) {
        Comparator<Capability> comparator;
        if (SORT_BY_TECHNOLOGY_COUNT.equals(sortBy)) {
            comparator = Comparator.comparingInt((Capability capability) -> capability.getTechnologyIds().size())
                    .thenComparing(Capability::getName, String.CASE_INSENSITIVE_ORDER);
        } else {
            comparator = Comparator.comparing(Capability::getName, String.CASE_INSENSITIVE_ORDER);
        }

        if (SORT_DESC.equals(direction)) {
            comparator = comparator.reversed();
        }

        return capabilities.stream()
                .sorted(comparator)
                .toList();
    }
}
