package org.dromara.easyws.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "easyws")
public class EasyWsProperties {

    private String endpoint = "/easyws";
    private int maxConnections = 10_000;
    private final Transport transport = new Transport();
    private final Auth auth = new Auth();
    private final Heartbeat heartbeat = new Heartbeat();
    private final Reconnect reconnect = new Reconnect();
    private final Message message = new Message();
    private final Cluster cluster = new Cluster();

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public int getMaxConnections() {
        return maxConnections;
    }

    public void setMaxConnections(int maxConnections) {
        this.maxConnections = maxConnections;
    }

    public Transport getTransport() {
        return transport;
    }

    public Auth getAuth() {
        return auth;
    }

    public Heartbeat getHeartbeat() {
        return heartbeat;
    }

    public Reconnect getReconnect() {
        return reconnect;
    }

    public Message getMessage() {
        return message;
    }

    public Cluster getCluster() {
        return cluster;
    }

    public static class Transport {
        private String mode = "ws";
        private List<String> trustedProxies = new ArrayList<>();

        public String getMode() {
            return mode;
        }

        public void setMode(String mode) {
            this.mode = mode;
        }

        public List<String> getTrustedProxies() {
            return trustedProxies;
        }

        public void setTrustedProxies(List<String> trustedProxies) {
            this.trustedProxies = trustedProxies;
        }
    }

    public static class Auth {
        private Duration timeout = Duration.ofSeconds(10);
        private List<User> users = new ArrayList<>();
        private final Token token = new Token();

        public Duration getTimeout() {
            return timeout;
        }

        public void setTimeout(Duration timeout) {
            this.timeout = timeout;
        }

        public List<User> getUsers() {
            return users;
        }

        public void setUsers(List<User> users) {
            this.users = users;
        }

        public Token getToken() {
            return token;
        }
    }

    public static class Token {
        private String hmacSecret;

        public String getHmacSecret() {
            return hmacSecret;
        }

        public void setHmacSecret(String hmacSecret) {
            this.hmacSecret = hmacSecret;
        }
    }

    public static class User {
        private String username;
        private String password;
        private String subject;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }
    }

    public static class Heartbeat {
        private Duration interval = Duration.ofSeconds(15);
        private int allowedMisses = 2;

        public Duration getInterval() {
            return interval;
        }

        public void setInterval(Duration interval) {
            this.interval = interval;
        }

        public int getAllowedMisses() {
            return allowedMisses;
        }

        public void setAllowedMisses(int allowedMisses) {
            this.allowedMisses = allowedMisses;
        }
    }

    public static class Reconnect {
        private Duration retain = Duration.ofSeconds(60);

        public Duration getRetain() {
            return retain;
        }

        public void setRetain(Duration retain) {
            this.retain = retain;
        }
    }

    public static class Message {
        private int maxPayloadBytes = 64 * 1024;

        public int getMaxPayloadBytes() {
            return maxPayloadBytes;
        }

        public void setMaxPayloadBytes(int maxPayloadBytes) {
            this.maxPayloadBytes = maxPayloadBytes;
        }
    }

    public static class Cluster {
        private String mode = "local";
        private String nodeId;
        private Duration deliveryTimeout = Duration.ofSeconds(2);
        private String redisKeyPrefix = "easyws";

        public String getMode() {
            return mode;
        }

        public void setMode(String mode) {
            this.mode = mode;
        }

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(String nodeId) {
            this.nodeId = nodeId;
        }

        public Duration getDeliveryTimeout() {
            return deliveryTimeout;
        }

        public void setDeliveryTimeout(Duration deliveryTimeout) {
            this.deliveryTimeout = deliveryTimeout;
        }

        public String getRedisKeyPrefix() {
            return redisKeyPrefix;
        }

        public void setRedisKeyPrefix(String redisKeyPrefix) {
            this.redisKeyPrefix = redisKeyPrefix;
        }
    }
}
