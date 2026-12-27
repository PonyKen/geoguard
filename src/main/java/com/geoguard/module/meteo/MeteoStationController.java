package com.geoguard.module.meteo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.geoguard.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * 气象站 HTTP 接口控制器（对外入口：接收请求 → 查库 → 组装标准 JSON 返回）。
 */
@RestController                        // 声明 JSON 接口控制器：返回值由内置 Jackson 自动序列化为 JSON
@RequestMapping("/api/meteo/stations") // 本类所有接口的统一路径前缀
public class MeteoStationController {

    private final MeteoStationMapper stationMapper; // 数据库查询帮手
    private final ObjectMapper objectMapper;        // Spring 内置 JSON 解析工具

    // 构造方法注入（依赖注入 DI）：Spring 启动时自动传入帮手对象，无需手动 new
    public MeteoStationController(MeteoStationMapper stationMapper, ObjectMapper objectMapper) {
        this.stationMapper = stationMapper;
        this.objectMapper = objectMapper;
    }

    /**
     * 接口 1：获取全部自动气象站最新观测数据
     * 完整接口路径：GET /api/meteo/stations/latest
     */
    @GetMapping("/latest")
    public Result<Map<String, Object>> getLatestStationsGeoJson() throws Exception {
        // 1. 调用 Mapper 查询数据库，拿到每个站最新一条记录
        List<StationLatestVO> rows = stationMapper.selectLatestStations();
        return buildGeoJsonResult(rows);
    }

    /**
     * 接口 2（新写的）：按省份获取自动气象站最新观测数据
     * GET /api/meteo/stations/by-province?province=北京
     */
    @GetMapping("/by-province")
    public Result<Map<String, Object>> getStationsByProvince(@RequestParam("province") String province) throws Exception {
        List<StationLatestVO> rows = stationMapper.selectStationsByProvince(province);
        return buildGeoJsonResult(rows);
    }

    /**
     * 公共辅助方法：把站点列表组装成统一格式的 GeoJSON 返回体
     * （private 表示只在当前类内部调用，不对外暴露接口）
     */
    private Result<Map<String, Object>> buildGeoJsonResult(List<StationLatestVO> rows) throws Exception{
        List<Map<String, Object>> features = new ArrayList<>();
        for (StationLatestVO row : rows){
            Map<String, Object> props = new LinkedHashMap<>();
            props.put("stationCode", row.getStationCode());
            props.put("stationName", row.getStationName());
            props.put("province", row.getProvince());
            props.put("elevationM", row.getElevationM());
            props.put("obsTime", row.getObsTime());
            props.put("rain1h", row.getRain1h());
            props.put("tempC", row.getTempC());
            props.put("humidity", row.getHumidity());
            props.put("windSpeed", row.getWindSpeed());
            props.put("windDir", row.getWindDir());

            Map<String, Object> feature = new LinkedHashMap<>();
            feature.put("type", "Feature");
            feature.put("geometry", objectMapper.readTree(row.getGeomJson()));
            feature.put("properties", props);
            features.add(feature);
        }

        Map<String, Object> featureCollection = new LinkedHashMap<>();
        featureCollection.put("type", "FeatureCollection");
        featureCollection.put("features", features);

        return Result.ok(featureCollection);
    }
}
