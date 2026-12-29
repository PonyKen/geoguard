package com.geoguard.module.meteo;

import com.geoguard.common.Result;
import org.springframework.web.bind.annotation.*;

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
    public Result<Map<String, Object>> getLatestStationsGeoJson() {
        return Result.ok(stationService.getLatestGeoJson());
    }

    /**
     * 接口 2（新写的）：按省份获取自动气象站最新观测数据
     * GET /api/meteo/stations/by-province?province=北京
     */
    @GetMapping("/by-province")
    public Result<Map<String, Object>> getStationsByProvince(@RequestParam("province") String province) {
        return Result.ok(stationService.getGeoJsonByProvince(province));
    }

    //接口3：获取站点总数
    @GetMapping("/count")
    public Result<Long> count() {
        return Result.ok(stationService.count());
    }

    /**
     * 接口 4：新增自动气象站
     * POST /api/meteo/stations
     */
    @PostMapping
    public Result<Void> createStation(@RequestBody StationCreateDTO dto) {
        stationService.createStation(dto);
        return Result.ok();
    }

    /**
     * 接口 5：修改气象站信息
     * PUT /api/meteo/stations/{stationCode}
     */
    @PutMapping("/{stationCode}")
    public Result<Void> updateStation(
            @PathVariable("stationCode") String stationCode,
            @RequestBody StationUpdateDTO dto) {
        stationService.updateStation(stationCode, dto);
        return Result.ok();
    }

    /**
     * 接口 6：删除气象站（联动删除其观测记录）
     * DELETE /api/meteo/stations/{stationCode}
     */
    @DeleteMapping("/{stationCode}")
    public Result<Void> deleteStation(@PathVariable("stationCode") String stationCode) {
        stationService.deleteStation(stationCode);
        return Result.ok();
    }

    /**
     * 接口 7：查询单个气象站最新详情
     * GET /api/meteo/stations/{stationCode}
     */
    @GetMapping("/{stationCode}")
    public Result<StationLatestVO> getStationDetail(@PathVariable("stationCode") String stationCode) {
        return Result.ok(stationService.selectLatestByCode(stationCode));
    }

    /**
     * 给指定气象站上报一条新观测记录
     * POST /api/meteo/stations/{stationCode}/obs
     */
    @PostMapping("/{stationCode}/obs")
    public Result<Void> reportObs(@PathVariable("stationCode") String stationCode, @RequestBody ObsCreateDTO dto){
        stationService.reportObs(stationCode, dto);
        return Result.ok();
    }

    /**
     * 接口 9：查询某气象站历史观测序列
     * GET /api/meteo/stations/{stationCode}/obs?limit=24
     */
    @GetMapping("/{stationCode}/obs")
    public Result<List<StationObsVO>> getObsHistory(
            @PathVariable("stationCode") String stationCode,
            @RequestParam(value = "limit", defaultValue = "24") int limit) {
        return Result.ok(stationService.getObsHistory(stationCode, limit));
    }
}
