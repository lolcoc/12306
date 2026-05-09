package com.example.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 数据初始化配置
 *
 * @author lifei
 * @date 2026/3/17
 */
@Data
@Component
@ConfigurationProperties(prefix = "data.init")
public class DataInitProperties {

    /**
     * 是否启用数据初始化
     */
    private boolean enabled = true;

    /**
     * 是否在已有数据时跳过初始化
     */
    private boolean skipIfDataExists = true;

    /**
     * 初始化数据的天数范围（从今天起多少天）
     */
    private int daysRange = 7;

    /**
     * 每天每个车次每种席别的默认票数
     */
    private int defaultSeatsPerTrain = 200;
}
