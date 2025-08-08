package com.trafficdata.service;

import com.trafficdata.dto.TrafficPredictionDTO;
import com.trafficdata.dto.TrafficStatusDTO;
import com.trafficdata.model.TrafficFlow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 交通数据服务接口，处理交通数据的采集、分析和预测
 */
public interface TrafficDataService {
    
    /**
     * 批量保存交通流量数据
     */
    void batchSaveTrafficFlow(List<TrafficFlow> trafficFlows);
    
    /**
     * 获取指定路段的实时交通状态
     */
    TrafficStatusDTO getRealTimeTrafficStatus(String roadSegmentCode);
    
    /**
     * 获取指定区域的交通状况概览
     */
    Map<String, TrafficStatusDTO> getAreaTrafficOverview(String areaCode);
    
    /**
     * 查询历史交通流量数据
     */
    Page<TrafficFlow> queryHistoricalTrafficData(
            String roadSegmentCode, 
            LocalDateTime startTime, 
            LocalDateTime endTime, 
            Pageable pageable);
    
    /**
     * 预测指定路段未来的交通状况
     */
    TrafficPredictionDTO predictTraffic(String roadSegmentCode, int hours);
    
    /**
     * 获取当前城市拥堵热点区域
     */
    List<Map<String, Object>> getCongestionHotspots(int limit);
    
    /**
     * 分析交通流量变化趋势
     */
    Map<String, Object> analyzeTrafficTrend(
            String roadSegmentCode, 
            LocalDateTime startTime, 
            LocalDateTime endTime, 
            String timeGranularity); // 时间粒度：hour/day/week
}
