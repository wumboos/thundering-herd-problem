package com.demo.loadtester.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "load-tester")
public class LoadTesterProperties {

    private Default defaultConfig = new Default();
    private Max max = new Max();

    public Default getDefault() {
        return defaultConfig;
    }

    public void setDefault(Default defaultConfig) {
        this.defaultConfig = defaultConfig;
    }

    public Max getMax() {
        return max;
    }

    public void setMax(Max max) {
        this.max = max;
    }

    public static class Default {
        private int concurrentUsers = 10;
        private int durationSeconds = 30;
        private int timeoutSeconds = 30;
        private int rateLimitPerSecond = 100;

        public int getConcurrentUsers() {
            return concurrentUsers;
        }

        public void setConcurrentUsers(int concurrentUsers) {
            this.concurrentUsers = concurrentUsers;
        }

        public int getDurationSeconds() {
            return durationSeconds;
        }

        public void setDurationSeconds(int durationSeconds) {
            this.durationSeconds = durationSeconds;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public int getRateLimitPerSecond() {
            return rateLimitPerSecond;
        }

        public void setRateLimitPerSecond(int rateLimitPerSecond) {
            this.rateLimitPerSecond = rateLimitPerSecond;
        }
    }

    public static class Max {
        private int concurrentUsers = 1000;
        private int durationSeconds = 300;
        private int rateLimitPerSecond = 1000;

        public int getConcurrentUsers() {
            return concurrentUsers;
        }

        public void setConcurrentUsers(int concurrentUsers) {
            this.concurrentUsers = concurrentUsers;
        }

        public int getDurationSeconds() {
            return durationSeconds;
        }

        public void setDurationSeconds(int durationSeconds) {
            this.durationSeconds = durationSeconds;
        }

        public int getRateLimitPerSecond() {
            return rateLimitPerSecond;
        }

        public void setRateLimitPerSecond(int rateLimitPerSecond) {
            this.rateLimitPerSecond = rateLimitPerSecond;
        }
    }
}