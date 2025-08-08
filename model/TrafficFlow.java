package com.trafficdata.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 交通流量数据模型，存储道路实时车流量信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "traffic_flow")
public class TrafficFlow {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // 监测点ID，关联到具体的交通监测设备
    @Column(nullable = false)
    private String monitorPointId;
    
    // 道路名称
    @Column(nullable = false)
    private String roadName;
    
    // 路段编码
    private String roadSegmentCode;
    
    // 方向（东/南/西/北/双向）
    private String direction;
    
    // 实时车流量（辆/小时）
    @Column(nullable = false)
    private Integer flowRate;
    
    // 平均车速（km/h）
    private Double averageSpeed;
    
    // 道路拥堵指数（0-10，数值越大越拥堵）
    private Integer congestionIndex;
    
    // 数据采集时间
    @Column(nullable = false)
    private LocalDateTime collectionTime;
    
    // 数据状态（有效/无效/可疑）
    @Column(nullable = false)
    private String dataStatus = "valid";
    
    // 数据来源（摄像头/线圈检测器/浮动车GPS等）
    private String dataSource;
    
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
