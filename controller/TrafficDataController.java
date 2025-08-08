package com.trafficdata.controller;

import com.trafficdata.dto.ApiResponse;
import com.trafficdata.dto.TrafficPredictionDTO;
import com.trafficdata.dto.TrafficStatusDTO;
import com.trafficdata.model.TrafficFlow;
import com.trafficdata.service.TrafficDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 交通数据API控制器，提供交通数据查询、分析和预测接口
 */
@RestController
@RequestMapping("/api/v1/traffic-data")
@RequiredArgsConstructor
@Tag(name = "交通数据接口", description = "提供交通流量查询、分析和预测服务")
public class TrafficDataController {
    
    private final TrafficDataService trafficDataService;
    
    @Operation(summary = "获取路段实时交通状态")
    @GetMapping("/realtime/{roadSegmentCode}")
    public ApiResponse<TrafficStatusDTO> getRealTimeTraffic(
            @Parameter(description = "路段编码") @PathVariable String roadSegmentCode) {
        return ApiResponse.success(trafficDataService.getRealTimeTrafficStatus(roadSegmentCode));
    }
    
    @Operation(summary = "获取区域交通概览")
    @GetMapping("/overview/{areaCode}")
    public ApiResponse<Map<String, TrafficStatusDTO>> getAreaTrafficOverview(
            @Parameter(description = "区域编码") @PathVariable String areaCode) {
        return ApiResponse.success(trafficDataService.getAreaTrafficOverview(areaCode));
    }
    
    @Operation(summary = "查询历史交通数据")
    @GetMapping("/historical")
    public ApiResponse<Page<TrafficFlow>> getHistoricalData(
            @Parameter(description = "路段编码") @RequestParam String roadSegmentCode,
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            Pageable pageable) {
        return ApiResponse.success(trafficDataService.queryHistoricalTrafficData(
                roadSegmentCode, startTime, endTime, pageable));
    }
    
    @Operation(summary = "预测路段交通状况")
    @GetMapping("/prediction/{roadSegmentCode}")
    public ApiResponse<TrafficPredictionDTO> predictTraffic(
            @Parameter(description = "路段编码") @PathVariable String roadSegmentCode,
            @Parameter(description = "预测小时数") @RequestParam(defaultValue = "1") int hours) {
        return ApiResponse.success(trafficDataService.predictTraffic(roadSegmentCode, hours));
    }
    
    @Operation(summary = "获取拥堵热点区域")
    @GetMapping("/hotspots")
    public ApiResponse<List<Map<String, Object>>> getCongestionHotspots(
            @Parameter(description = "返回数量限制") @RequestParam(defaultValue = "5") int limit) {
        return ApiResponse.success(trafficDataService.getCongestionHotspots(limit));
    }
    
    @Operation(summary = "分析交通流量趋势")
    @GetMapping("/trend")
    public ApiResponse<Map<String, Object>> analyzeTrafficTrend(
            @Parameter(description = "路段编码") @RequestParam String roadSegmentCode,
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @Parameter(description = "时间粒度(hour/day/week)") @RequestParam(defaultValue = "hour") String timeGranularity) {
        return ApiResponse.success(trafficDataService.analyzeTrafficTrend(
                roadSegmentCode, startTime, endTime, timeGranularity));
    }
}
