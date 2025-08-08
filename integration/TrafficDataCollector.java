package com.trafficdata.integration;

import com.trafficdata.model.TrafficFlow;
import com.trafficdata.service.TrafficDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

/**
 * 交通数据采集器，模拟从各种设备采集交通数据
 * 实际项目中会对接真实的交通监测设备或第三方数据接口
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TrafficDataCollector {
    
    private final TrafficDataService trafficDataService;
    private final Random random = new Random();
    
    // 模拟路段编码
    private static final List<String> ROAD_SEGMENTS = List.of(
            "RS001", "RS002", "RS003", "RS004", "RS005",
            "RS006", "RS007", "RS008", "RS009", "RS010"
    );
    
    // 道路名称映射
    private static final Map<String, String> ROAD_NAMES = Map.of(
            "RS001", "长安街",
            "RS002", "中关村大街",
            "RS003", "朝阳路",
            "RS004", "复兴路",
            "RS005", "二环路",
            "RS006", "三环路",
            "RS007", "四环路",
            "RS008", "五环路",
            "RS009", "京顺路",
            "RS010", "机场高速"
    );
    
    // 每30秒采集一次数据（实际项目中频率根据需求调整）
    @Scheduled(fixedRate = 30000)
    public void collectTrafficData() {
        log.info("开始采集交通数据...");
        
        // 模拟从各个监测点采集数据
        List<TrafficFlow> trafficFlows = ROAD_SEGMENTS.stream().map(segmentCode -> {
            TrafficFlow flow = new TrafficFlow();
            flow.setMonitorPointId("MP" + segmentCode.substring(2));
            flow.setRoadSegmentCode(segmentCode);
            flow.setRoadName(ROAD_NAMES.get(segmentCode));
            flow.setDirection(getRandomDirection());
            
            // 模拟车流量（根据时间段调整，模拟早晚高峰）
            int baseFlow = getBaseFlowByTime();
            flow.setFlowRate(baseFlow + random.nextInt(100) - 50);
            
            // 根据车流量计算速度和拥堵指数
            flow.setAverageSpeed(calculateSpeed(flow.getFlowRate()));
            flow.setCongestionIndex(calculateCongestionIndex(flow.getFlowRate()));
            
            flow.setCollectionTime(LocalDateTime.now());
            flow.setDataSource(getRandomDataSource());
            flow.setDataStatus("valid");
            
            return flow;
        }).toList();
        
        // 批量保存采集的数据
        trafficDataService.batchSaveTrafficFlow(trafficFlows);
        log.info("交通数据采集完成，共采集 {} 条记录", trafficFlows.size());
    }
    
    // 根据时间段获取基础车流量（模拟高峰）
    private int getBaseFlowByTime() {
        int hour = LocalDateTime.now().getHour();
        // 早高峰 7-9点，晚高峰 17-19点
        if ((hour >= 7 && hour < 9) || (hour >= 17 && hour < 19)) {
            return 800 + random.nextInt(200);
        }
        // 平峰时段
        return 300 + random.nextInt(300);
    }
    
    // 根据车流量计算速度
    private double calculateSpeed(int flowRate) {
        if (flowRate > 800) {
            return 20 + random.nextDouble() * 10; // 拥堵
        } else if (flowRate > 500) {
            return 30 + random.nextDouble() * 15; // 缓行
        } else {
            return 50 + random.nextDouble() * 20; // 畅通
        }
    }
    
    // 根据车流量计算拥堵指数
    private int calculateCongestionIndex(int flowRate) {
        if (flowRate > 900) {
            return 8 + random.nextInt(3); // 严重拥堵
        } else if (flowRate > 700) {
            return 6 + random.nextInt(2); // 中度拥堵
        } else if (flowRate > 500) {
            return 4 + random.nextInt(2); // 轻度拥堵
        } else if (flowRate > 300) {
            return 2 + random.nextInt(2); // 基本畅通
        } else {
            return 0 + random.nextInt(2); // 畅通
        }
    }
    
    // 随机生成方向
    private String getRandomDirection() {
        List<String> directions = List.of("东", "南", "西", "北", "双向");
        return directions.get(random.nextInt(directions.size()));
    }
    
    // 随机生成数据来源
    private String getRandomDataSource() {
        List<String> sources = List.of("摄像头", "线圈检测器", "浮动车GPS", "雷达检测器");
        return sources.get(random.nextInt(sources.size()));
    }
}
