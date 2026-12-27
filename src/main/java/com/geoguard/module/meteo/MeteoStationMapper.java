package com.geoguard.module.meteo;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 气象站数据访问层（Mapper，相当于后端的数据库 API 层）。
 * 只需声明接口与 SQL，无需手写实现类：MyBatis 启动时会通过动态代理自动生成执行代码。
 */
public interface MeteoStationMapper {

    /**
     * 查询所有气象站最新一期观测记录（含 GeoJSON 坐标）。
     * 要点：
     * - DISTINCT ON (s.station_code) 为 PostgreSQL 独有语法，按站号去重并保留 ORDER BY 首条（最新时间）；
     * - DISTINCT ON 括号里的字段必须排在 ORDER BY 最前面；
     * - AS 后的驼峰别名必须与 StationLatestVO 字段完全一致；
     * - ST_AsGeoJSON(s.geom) 将 PostGIS 二进制点转为标准 GeoJSON 字符串。
     *
     * @return 多条站点记录列表（相当于 TS 的 StationLatestVO[]）
     */
    @Select("""
        SELECT DISTINCT ON (s.station_code)
            s.station_code       AS stationCode,
            s.station_name       AS stationName,
            s.province           AS province,
            s.elevation_m        AS elevationM,
            o.obs_time           AS obsTime,
            o.rain_1h            AS rain1h,
            o.temp_c             AS tempC,
            o.humidity           AS humidity,
            o.wind_speed         AS windSpeed,
            o.wind_dir           AS windDir,
            ST_AsGeoJSON(s.geom) AS geomJson
        FROM meteo_station s
        JOIN meteo_obs o ON s.station_code = o.station_code
        ORDER BY s.station_code, o.obs_time DESC
        """)
    List<StationLatestVO> selectLatestStations();

    @Select("""
        SELECT DISTINCT ON (s.station_code)
            s.station_code       AS stationCode,
            s.station_name       AS stationName,
            s.province           AS province,
            s.elevation_m        AS elevationM,
            o.obs_time           AS obsTime,
            o.rain_1h            AS rain1h,
            o.temp_c             AS tempC,
            o.humidity           AS humidity,
            o.wind_speed         AS windSpeed,
            o.wind_dir           AS windDir,
            ST_AsGeoJSON(s.geom) AS geomJson
        FROM meteo_station s
        JOIN meteo_obs o ON s.station_code = o.station_code
        WHERE s.province = #{province}
        ORDER BY s.station_code, o.obs_time DESC
        """)
    List<StationLatestVO> selectStationsByProvince(@Param("province") String province);

    //获取站点总数
    @Select("""
        SELECT COUNT(*)
        FROM meteo_station
        """)
    Long countStations();
}
