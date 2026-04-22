package com.zync.api.v1;

import com.zync.dto.GlobalSearchResponse;
import com.zync.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchV1Controller {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<GlobalSearchResponse> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "users,events,posts") String types,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        List<String> parsed = Arrays.stream(types.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isBlank())
                .toList();
        return ResponseEntity.ok(searchService.search(q, parsed, page, size));
    }
}
