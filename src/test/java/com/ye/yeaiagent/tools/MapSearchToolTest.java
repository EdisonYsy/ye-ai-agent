package com.ye.yeaiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MapSearchToolTest {
    @Value("${gaodemap-api.api-key}")
    private String gaodeApiKey;
    @Test
    void searchWalkingRouteBetweenLocations() {
        MapSearchTool mapSearchTool = new MapSearchTool(gaodeApiKey);
        String result = mapSearchTool.searchWalkingRouteBetweenLocations("北京市朝阳公园","北京市海淀区海淀公园");
        Assertions.assertNotNull(result);
    }
}