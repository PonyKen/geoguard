package com.geoguard.module.meteo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 气象站业务逻辑层（Service：负责把数据库查出的原始行加工成业务需要的结构）
 */
@Service  // 关键注解：告诉 Spring 把这个类交给容器管理，供 Controller 注入使用
public class MeteoStationService {

    private final MeteoStationMapper stationMapper;
    private final ObjectMapper objectMapper;

    // 构造方法注入：现在由 Service 拿着 Mapper 和 ObjectMapper 干活
    public MeteoStationService(MeteoStationMapper stationMapper, ObjectMapper objectMapper) {
        this.stationMapper = stationMapper;
        this.objectMapper = objectMapper;
    }

    /**
     * 业务 1：获取全部气象站最新 GeoJSON
     */
    public Map<String, Object> getLatestGeoJson() throws Exception {
        List<StationLatestVO> rows = stationMapper.selectLatestStations();
        return buildFeatureCollection(rows);
    }

    /**
     * 业务 2：按省份获取气象站最新 GeoJSON
     */
    public Map<String, Object> getGeoJsonByProvince(String province) throws Exception {
        List<StationLatestVO> rows = stationMapper.selectStationsByProvince(province);
        return buildFeatureCollection(rows);
    }

    /**
     * 业务 3：统计气象站总数
     */
    public Long count() {
        return stationMapper.countStations();
    }

    /**
     * 私有工具：把站点列表拼装成纯 GeoJSON FeatureCollection（不包 Result）
     */
    private Map<String, Object> buildFeatureCollection(List<StationLatestVO> rows) throws Exception {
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
            feature.put("geometry", objectMapper.readTree(row.getGeomJson()));
            feature.put("properties", props);
            features.add(feature);
        }

        Map<String, Object> featureCollection = new LinkedHashMap<>();
        featureCollection.put("type", "FeatureCollection");
        featureCollection.put("features", features);
        return featureCollection;
    }
}
