package com.geoguard.module.meteo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
    public Map<String, Object> getLatestGeoJson() {
        List<StationLatestVO> rows = stationMapper.selectLatestStations();
        return buildFeatureCollection(rows);
    }

    /**
     * 业务 2：按省份获取气象站最新 GeoJSON
     */
    public Map<String, Object> getGeoJsonByProvince(String province) {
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
     * 业务 4：新增气象站（校验参数合法性后写入 PostGIS）
     */
    public void createStation(StationCreateDTO dto){
        if (dto.getStationCode() == null || dto.getStationCode().isBlank()) {
            throw new IllegalArgumentException("站号不能为空");
        }
        if (dto.getStationName() == null || dto.getStationName().isBlank()) {
            throw new IllegalArgumentException("站名不能为空");
        }
        if (dto.getProvince() == null || dto.getProvince().isBlank()) {
            throw new IllegalArgumentException("省份不能为空");
        }
        if (dto.getLon() == null || dto.getLat() == null
                || dto.getLon() < -180 || dto.getLon() > 180
                || dto.getLat() < -90 || dto.getLat() > 90) {
            throw new IllegalArgumentException("经纬度不合法");
        }
        if (dto.getElevationM() == null) {
            dto.setElevationM(0.0);
        }
        stationMapper.insertStation(dto);
    }

    /**
     * 业务 5：修改气象站信息
     */
    public void updateStation(String stationCode, StationUpdateDTO dto){
        if (stationCode == null || stationCode.isBlank()) {
            throw new IllegalArgumentException("站号不能为空");
        }
        if (dto.getStationName() == null || dto.getStationName().isBlank()) {
            throw new IllegalArgumentException("站名不能为空");
        }
        if (dto.getProvince() == null || dto.getProvince().isBlank()) {
            throw new IllegalArgumentException("省份不能为空");
        }
        if (dto.getLon() == null || dto.getLat() == null
                || dto.getLon() < -180 || dto.getLon() > 180
                || dto.getLat() < -90 || dto.getLat() > 90) {
            throw new IllegalArgumentException("经纬度不合法");
        }
        if (dto.getElevationM() == null) {
            dto.setElevationM(0.0);
        }

        int updated = stationMapper.updateStation(stationCode, dto);
        if (updated == 0) {
            throw new IllegalArgumentException("站点不存在: " + stationCode);
        }
    }

    /**
     * 业务 6：删除气象站（开启事务：先删观测记录，再删站点本身）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteStation(String stationCode) {
        if (stationCode == null || stationCode.isBlank()) {
            throw new IllegalArgumentException("站号不能为空");
        }
        stationMapper.deleteObsByStationCode(stationCode);
        int deleted = stationMapper.deleteStationByCode(stationCode);
        if (deleted == 0) {
            throw new IllegalArgumentException("站点不存在: " + stationCode);
        }
    }

    /**
     * 业务 7：查询单个气象站最新详情
     */
    public StationLatestVO selectLatestByCode(String stationCode) {
        if (stationCode == null || stationCode.isBlank()) {
            throw new IllegalArgumentException("站号不能为空");
        }

        StationLatestVO stationLatestVO = stationMapper.selectLatestByCode(stationCode);
        if (stationLatestVO == null) {
            throw new IllegalArgumentException("站点不存在: " + stationCode);
        }

        return stationLatestVO;
    }

    /**
     * 给指定气象站上报一条新观测记录
     */
    public void reportObs(String stationCode, ObsCreateDTO dto){
        if (stationCode == null || stationCode.isBlank()) {
            throw new IllegalArgumentException("站号不能为空");
        }

        if (stationMapper.countByStationCode(stationCode) == 0) {
            throw new IllegalArgumentException("站点不存在: " + stationCode);
        }

        if (dto.getRain1h() == null) {
            dto.setRain1h(0.0);
        } else if (dto.getRain1h() < 0) {
            throw new IllegalArgumentException("1小时降雨量不能为负数");
        }
        if (dto.getHumidity() != null && (dto.getHumidity() < 0 || dto.getHumidity() > 100)) {
            throw new IllegalArgumentException("相对湿度必须在 0~100 之间");
        }
        if (dto.getWindSpeed() != null && dto.getWindSpeed() < 0) {
            throw new IllegalArgumentException("风速不能为负数");
        }
        if (dto.getWindDir() != null && (dto.getWindDir() < 0 || dto.getWindDir() > 360)) {
            throw new IllegalArgumentException("风向必须在 0~360 度之间");
        }

        if (dto.getObsTime() == null) {
            dto.setObsTime(LocalDateTime.now());
        }

        stationMapper.insertObs(stationCode, dto);
    }

    /**
     * 私有工具：把站点列表拼装成纯 GeoJSON FeatureCollection（不包 Result）
     */
    private Map<String, Object> buildFeatureCollection(List<StationLatestVO> rows) {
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
            try {
                feature.put("geometry", objectMapper.readTree(row.getGeomJson()));
            } catch (Exception e) {
                throw new RuntimeException("GeoJSON 解析失败", e);
            }
            feature.put("properties", props);
            features.add(feature);
        }

        Map<String, Object> featureCollection = new LinkedHashMap<>();
        featureCollection.put("type", "FeatureCollection");
        featureCollection.put("features", features);
        return featureCollection;
    }

    /**
     * 业务 9：查询某气象站历史观测序列
     */
    public List<StationObsVO> getObsHistory(String stationCode, Integer limit){
        if (stationCode == null || stationCode.isBlank()) {
            throw new IllegalArgumentException("站号不能为空");
        }
        if (limit == null || limit < 1 || limit > 168) {
            throw new IllegalArgumentException("limit 必须在 1~168 之间");
        }
        if(stationMapper.countByStationCode(stationCode) == 0){
            throw new IllegalArgumentException("站点不存在: " + stationCode);
        }
        return stationMapper.selectObsHistory(stationCode, limit);
    }
}
