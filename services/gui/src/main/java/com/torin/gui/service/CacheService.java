package com.torin.gui.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.torin.gui.dto.HandlerViewDto;

@Service
public class CacheService {
    private ConcurrentHashMap<Long, HandlerViewDto> handlers = new ConcurrentHashMap<>();

    public List<HandlerViewDto> getHandlers() {
        return new ArrayList<>(handlers.values());
    }

    public void updateHandlers(List<HandlerViewDto> newHandlers) {
        handlers = newHandlers.stream()
                .collect(Collectors.toConcurrentMap(HandlerViewDto::getId, dto -> dto, (oldDto, newDto) -> newDto, ConcurrentHashMap::new));
    }
}
