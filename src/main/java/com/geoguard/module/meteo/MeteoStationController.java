package com.geoguard.module.meteo;

import com.geoguard.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * 气象站 HTTP 接口控制器（只管接请求、调 Service、包 Result 返回）
 */
@RestController                           // 声明 JSON 接口控制器：返回值由内置 Jackson 自动序列化为 JSON
@RequestMapping("/api/meteo/stations") // 本类所有接口的统一路径前缀
public class MeteoStationController {

    private final MeteoStationService stationService;

    // 构造方法注入（依赖注入 DI）：Spring 启动时自动传入帮手对象，无需手动 new
    public MeteoStationController(MeteoStationService stationService) {
        this.stationService = stationService;
    }

    /**
     * 接口 1：获取全部自动气象站最新观测数据
     * 完整接口路径：GET /api/meteo/stations/latest
     */
    @GetMapping("/latest")
    public Result<Map<String, Object>> getLatestStationsGeoJson() throws Exception {
        return Result.ok(stationService.getLatestGeoJson());
    }

    /**
     * 接口 2（新写的）：按省份获取自动气象站最新观测数据
     * GET /api/meteo/stations/by-province?province=北京
     */
    @GetMapping("/by-province")
    public Result<Map<String, Object>> getStationsByProvince(@RequestParam("province") String province) throws Exception {
        return Result.ok(stationService.getGeoJsonByProvince(province));
    }

    //获取站点总数
    @GetMapping("/count")
    public Result<Long> count() {
        return Result.ok(stationService.count());
    }
}
