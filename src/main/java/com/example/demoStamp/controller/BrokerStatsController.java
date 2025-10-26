package com.example.demoStamp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.broker.SimpleBrokerMessageHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.socket.config.WebSocketMessageBrokerStats;

import java.util.HashMap;
import java.util.Map;

@RestController
public class BrokerStatsController {

    @Autowired
    private WebSocketMessageBrokerStats brokerStats;

    @GetMapping("/broker/stats")
    public Map<String, Object> getBrokerStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("summary", brokerStats.toString());
        stats.put("sessionStats", brokerStats.getWebSocketSessionStatsInfo());
        stats.put("inboundStats", brokerStats.getClientInboundExecutorStatsInfo());
        stats.put("outboundStats", brokerStats.getClientOutboundExecutorStatsInfo());
        stats.put("schedulerStats", brokerStats.getSockJsTaskSchedulerStatsInfo());
        return stats;
    }
}
