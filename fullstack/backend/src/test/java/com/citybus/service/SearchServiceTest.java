package com.citybus.service;

import com.citybus.dto.SearchResultDto;
import com.citybus.entity.BusRoute;
import com.citybus.entity.BusStop;
import com.citybus.repository.BusStopRepository;
import com.citybus.repository.StopSearchIndexRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class SearchServiceTest {

    private BusStopRepository busStopRepository;
    private StopSearchIndexRepository indexRepository;
    private SettingService settingService;
    private SearchService searchService;

    @BeforeEach
    void setup() {
        busStopRepository = Mockito.mock(BusStopRepository.class);
        indexRepository = Mockito.mock(StopSearchIndexRepository.class);
        settingService = Mockito.mock(SettingService.class);
        when(settingService.getWeight(Mockito.anyString(), Mockito.anyDouble())).thenReturn(0.5);
        searchService = new SearchService(busStopRepository, indexRepository, settingService);
    }

    @Test
    void ranksStopsByCompositeScore() {
        BusRoute route = new BusRoute();
        route.setRouteNumber("101");
        route.setFrequencyScore(0.9);
        BusStop stopA = new BusStop();
        stopA.setId(1L);
        stopA.setDisplayName("Central");
        stopA.setPopularityScore(0.2);
        stopA.setRoute(route);
        BusStop stopB = new BusStop();
        stopB.setId(2L);
        stopB.setDisplayName("Museum");
        stopB.setPopularityScore(0.9);
        stopB.setRoute(route);
        when(busStopRepository.searchStops("central")).thenReturn(List.of(stopA, stopB));

        List<SearchResultDto> results = searchService.searchStops("Central");

        assertThat(results).hasSize(2);
        assertThat(results.get(0).getScore()).isGreaterThan(results.get(1).getScore());
    }
}
