package com.geoguard.module.meteo;

import lombok.Data;

@Data
public class StationUpdateDTO {
    private String stationName; // 站名（必填）
    private String province;    // 省份（必填）
    private Double elevationM;  // 海拔（选填，默认 0）
    private Double lon;         // 经度（-180 ~ 180）
    private Double lat;         // 纬度（-90 ~ 90）
}
