package com.geoguard.module.meteo;

import lombok.Data;

/**
 * 新增气象站入参对象（DTO = Data Transfer Object，专门接前端 POST 发来的 JSON）
 */
@Data
public class StationCreateDTO {
    private String stationCode; // 站号（必填、唯一）
    private String stationName; // 站名（必填）
    private String province;    // 省份（必填）
    private Double elevationM;  // 海拔（选填，默认 0）
    private Double lon;         // 经度（-180 ~ 180）
    private Double lat;         // 纬度（-90 ~ 90）
}
