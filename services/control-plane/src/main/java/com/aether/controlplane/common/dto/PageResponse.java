package com.aether.controlplane.common.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> resultPage) {
        return new PageResponse<>(resultPage.getContent(), resultPage.getNumber(), resultPage.getSize(),
            resultPage.getTotalElements(), resultPage.getTotalPages());
    }
}
