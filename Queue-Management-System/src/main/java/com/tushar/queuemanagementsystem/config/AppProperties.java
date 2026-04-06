package com.tushar.queuemanagementsystem.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Auth auth = new Auth();
    private final Queue queue = new Queue();
    private final Kafka kafka = new Kafka();

    public Jwt getJwt() {
        return jwt;
    }

    public Queue getQueue() {
        return queue;
    }

    public Auth getAuth() {
        return auth;
    }

    public Kafka getKafka() {
        return kafka;
    }

    public static class Jwt {
        private String secret;
        private long accessTokenMinutes;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getAccessTokenMinutes() { return accessTokenMinutes; }
        public void setAccessTokenMinutes(long accessTokenMinutes) { this.accessTokenMinutes = accessTokenMinutes; }
    }

    public static class Queue {
        private int nearThreshold = 3;

        public int getNearThreshold() { return nearThreshold; }
        public void setNearThreshold(int nearThreshold) { this.nearThreshold = nearThreshold; }
    }

    public static class Auth {
        private long otpTtlSeconds = 300;
        private int maxOtpPerWindow = 3;
        private long otpWindowSeconds = 600;

        public long getOtpTtlSeconds() { return otpTtlSeconds; }
        public void setOtpTtlSeconds(long otpTtlSeconds) { this.otpTtlSeconds = otpTtlSeconds; }
        public int getMaxOtpPerWindow() { return maxOtpPerWindow; }
        public void setMaxOtpPerWindow(int maxOtpPerWindow) { this.maxOtpPerWindow = maxOtpPerWindow; }
        public long getOtpWindowSeconds() { return otpWindowSeconds; }
        public void setOtpWindowSeconds(long otpWindowSeconds) { this.otpWindowSeconds = otpWindowSeconds; }
    }

    public static class Kafka {
        private String queueEventsTopic = "qms.queue.events";

        public String getQueueEventsTopic() { return queueEventsTopic; }
        public void setQueueEventsTopic(String queueEventsTopic) { this.queueEventsTopic = queueEventsTopic; }
    }
}


