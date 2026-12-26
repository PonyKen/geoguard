package com.geoguard.module.meteo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
     * 获取全部自动气象站最新观测数据（GeoJSON FeatureCollection 格式）。
     * 完整接口路径：GET /api/meteo/stations/latest
     */
    @GetMapping("/latest")
    public Map<String, Object> getLatestStationsGeoJson() throws Exception {
        // 1. 调用 Mapper 查询数据库，拿到每个站最新一条记录
        List<StationLatestVO> rows = stationMapper.selectLatestStations();

        // 2. 遍历记录，拼装为标准 GeoJSON features 数组（LinkedHashMap 可保持字段顺序）
        List<Map<String, Object>> features = new ArrayList<>();
        for (StationLatestVO row : rows) {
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
            // objectMapper.readTree() 相当于 JS 的 JSON.parse()，防止前端拿到带转义符的字符串
            feature.put("geometry", objectMapper.readTree(row.getGeomJson()));
            feature.put("properties", props);
            features.add(feature);
        }

        // 3. 封装为 GeoJSON FeatureCollection
        Map<String, Object> featureCollection = new LinkedHashMap<>();
        featureCollection.put("type", "FeatureCollection");
        featureCollection.put("features", features);

        // 4. 套上统一接口返回外衣 { code, message, data }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", featureCollection);
        return result;
    }
}
