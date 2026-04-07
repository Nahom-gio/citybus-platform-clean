package com.citybus.dto;

public class SearchResultDto {
    private Long stopId;
    private String stopName;
    private String routeNumber;
    private double score;

    public SearchResultDto(Long stopId, String stopName, String routeNumber, double score) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.routeNumber = routeNumber;
        this.score = score;
    }

    public Long getStopId() {
        return stopId;
    }

    public String getStopName() {
        return stopName;
    }

    public String getRouteNumber() {
        return routeNumber;
    }

    public double getScore() {
        return score;
    }
}
