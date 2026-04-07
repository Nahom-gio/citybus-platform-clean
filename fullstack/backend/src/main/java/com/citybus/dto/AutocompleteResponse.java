package com.citybus.dto;

public class AutocompleteResponse {
    private Long stopId;
    private String suggestion;

    public AutocompleteResponse(Long stopId, String suggestion) {
        this.stopId = stopId;
        this.suggestion = suggestion;
    }

    public Long getStopId() {
        return stopId;
    }

    public String getSuggestion() {
        return suggestion;
    }
}
