package com.citybus.controller;

import com.citybus.dto.AutocompleteResponse;
import com.citybus.dto.SearchRequestDto;
import com.citybus.dto.SearchResultDto;
import com.citybus.service.SearchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passenger")
public class PassengerSearchController {
    private final SearchService searchService;

    public PassengerSearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/search")
    public ResponseEntity<List<SearchResultDto>> search(@Valid @RequestBody SearchRequestDto request) {
        return ResponseEntity.ok(searchService.searchStops(request.getQuery()));
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<List<AutocompleteResponse>> autocomplete(@RequestParam String q) {
        return ResponseEntity.ok(searchService.autocomplete(q));
    }
}
