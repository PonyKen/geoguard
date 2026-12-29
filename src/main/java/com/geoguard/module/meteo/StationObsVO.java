package com.geoguard.module.meteo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StationObsVO {
    private LocalDateTime obsTime;
    private Double rain1h;
    private Double tempC;
    private Double humidity;
    private Double windSpeed;
    private Double windDir;
}