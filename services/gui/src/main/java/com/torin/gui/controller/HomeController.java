package com.torin.gui.controller;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.torin.gui.dto.HandlerActualState;
import com.torin.gui.dto.HandlerViewDto;
import com.torin.gui.service.*;

@Controller
public class HomeController {
    @Value("${key-for-logs-to-writers}")
    private String keyForLogsToWriters;
    
    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/")
    public String home(Model model) {

        HandlerViewDto[] handlers = homeService.getHandlersAndUpdateCache().block();
        long runningCount = Arrays.stream(handlers)
                .filter(x -> x.getActualState() == HandlerActualState.RUNNING)
                .count();

        long onlineWorkers = homeService.getWorkerOnline().block();
        model.addAttribute("handlers", handlers);
        model.addAttribute("handlersCount", handlers.length);
        model.addAttribute("runningCount", runningCount);
        model.addAttribute("keyForLogsWriters", keyForLogsToWriters);
        model.addAttribute("onlineWorker", onlineWorkers);

        return "home";
    }

    @GetMapping("/logs")
    public String logs(@RequestParam(required = false) String handlerId,
            @RequestParam(required = false) String filter, Model model) {
        model.addAttribute("handlerId", handlerId);
        model.addAttribute("filter", filter);
        model.addAttribute("title", handlerId != null && filter != null
                ? handlerId + "_" + filter
                : handlerId != null ? handlerId : filter);
        return "log";
    }
}
