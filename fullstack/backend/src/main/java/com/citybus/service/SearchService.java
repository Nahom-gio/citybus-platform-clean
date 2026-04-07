package com.citybus.service;

import com.citybus.dto.AutocompleteResponse;
import com.citybus.dto.SearchResultDto;
import com.citybus.entity.BusStop;
import com.citybus.entity.StopSearchIndex;
import com.citybus.repository.BusStopRepository;
import com.citybus.repository.StopSearchIndexRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SearchService {
    private final BusStopRepository busStopRepository;
    private final StopSearchIndexRepository stopSearchIndexRepository;
    private final SettingService settingService;

    public SearchService(BusStopRepository busStopRepository,
                         StopSearchIndexRepository stopSearchIndexRepository,
                         SettingService settingService) {
        this.busStopRepository = busStopRepository;
        this.stopSearchIndexRepository = stopSearchIndexRepository;
        this.settingService = settingService;
    }

    public List<SearchResultDto> searchStops(String query) {
        String normalized = normalizeQuery(query);
        List<BusStop> stops = busStopRepository.searchStops(normalized);
        double freqWeight = settingService.getWeight("search.weight.frequency", 0.6);
        double popWeight = settingService.getWeight("search.weight.popularity", 0.4);
        Map<Long, SearchResultDto> deduped = new LinkedHashMap<>();
        for (BusStop stop : stops) {
            double score = freqWeight * stop.getRoute().getFrequencyScore() + popWeight * stop.getPopularityScore();
            SearchResultDto dto = new SearchResultDto(stop.getId(), stop.getDisplayName(), stop.getRoute().getRouteNumber(), score);
            deduped.merge(stop.getId(), dto, (existing, incoming) -> existing.getScore() >= incoming.getScore() ? existing : incoming);
        }
        return deduped.values().stream()
                .sorted(Comparator.comparingDouble(SearchResultDto::getScore).reversed())
                .limit(20)
                .collect(Collectors.toList());
    }

    public List<AutocompleteResponse> autocomplete(String query) {
        String normalized = normalizeQuery(query);
        List<StopSearchIndex> tokens = stopSearchIndexRepository.findBySearchTokenContainingIgnoreCase(normalized);
        return tokens.stream()
                .collect(Collectors.toMap(
                        token -> token.getStop().getId(),
                        token -> new AutocompleteResponse(token.getStop().getId(), token.getStop().getDisplayName()),
                        (first, second) -> first))
                .values().stream()
                .limit(10)
                .collect(Collectors.toList());
    }

    private String normalizeQuery(String query) {
        return query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    }
}
