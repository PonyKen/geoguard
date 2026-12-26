package com.geoguard.module.meteo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 气象站最新观测数据对象（VO，相当于 TS 的 interface）。
 * 仅定义数据结构，用于承接数据库联查返回的每一行记录。
 * 注意：
 * 1. 字段名必须与 SQL 中 AS 的别名严格一致（区分大小写），否则映射为 null；
 * 2. 数字统一使用大写包装类型（Double），允许接收数据库 NULL 值防止报错。
 */
@Data // Lombok 注解：编译期自动生成所有字段的 getter / setter / toString
public class StationLatestVO {
    private String stationCode;     // 气象站编号
    private String stationName;     // 气象站名称
    private String province;        // 所属省份
    private Double elevationM;      // 海拔高度（米）
    private LocalDateTime obsTime;  // 最新观测时间
    private Double rain1h;          // 1 小时降雨量（mm）
    private Double tempC;           // 气温（℃）
    private Double humidity;        // 相对湿度（%）
    private Double windSpeed;       // 风速（m/s）
    private Double windDir;         // 风向（0~360°）
    private String geomJson;        // PostGIS ST_AsGeoJSON() 输出的 GeoJSON 字符串
}
