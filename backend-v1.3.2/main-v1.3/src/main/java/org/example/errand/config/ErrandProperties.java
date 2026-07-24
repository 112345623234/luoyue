package org.example.errand.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "errand")
public class ErrandProperties {

    private Headers headers = new Headers();
    private Token token = new Token();
    private Idempotency idempotency = new Idempotency();
    private Lock lock = new Lock();
    private Mq mq = new Mq();
    private Task task = new Task();
    private Auth auth = new Auth();
    private RateLimit rateLimit = new RateLimit();
    private Security security = new Security();

    public Headers getHeaders() {
        return headers;
    }

    public void setHeaders(Headers headers) {
        this.headers = headers;
    }

    public Token getToken() {
        return token;
    }

    public void setToken(Token token) {
        this.token = token;
    }

    public Idempotency getIdempotency() {
        return idempotency;
    }

    public void setIdempotency(Idempotency idempotency) {
        this.idempotency = idempotency;
    }

    public Lock getLock() {
        return lock;
    }

    public void setLock(Lock lock) {
        this.lock = lock;
    }

    public Mq getMq() {
        return mq;
    }

    public void setMq(Mq mq) {
        this.mq = mq;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public Auth getAuth() {
        return auth;
    }

    public void setAuth(Auth auth) {
        this.auth = auth;
    }

    public RateLimit getRateLimit() {
        return rateLimit;
    }

    public void setRateLimit(RateLimit rateLimit) {
        this.rateLimit = rateLimit;
    }

    public Security getSecurity() {
        return security;
    }

    public void setSecurity(Security security) {
        this.security = security;
    }

    public static class RateLimit {
        private String redisPrefix;
        private Integer loginWindowSeconds;
        private Integer loginMaxRequests;
        private Integer writeWindowSeconds;
        private Integer writeMaxRequests;

        public String getRedisPrefix() {
            return redisPrefix;
        }

        public void setRedisPrefix(String redisPrefix) {
            this.redisPrefix = redisPrefix;
        }

        public Integer getLoginWindowSeconds() {
            return loginWindowSeconds;
        }

        public void setLoginWindowSeconds(Integer loginWindowSeconds) {
            this.loginWindowSeconds = loginWindowSeconds;
        }

        public Integer getLoginMaxRequests() {
            return loginMaxRequests;
        }

        public void setLoginMaxRequests(Integer loginMaxRequests) {
            this.loginMaxRequests = loginMaxRequests;
        }

        public Integer getWriteWindowSeconds() {
            return writeWindowSeconds;
        }

        public void setWriteWindowSeconds(Integer writeWindowSeconds) {
            this.writeWindowSeconds = writeWindowSeconds;
        }

        public Integer getWriteMaxRequests() {
            return writeMaxRequests;
        }

        public void setWriteMaxRequests(Integer writeMaxRequests) {
            this.writeMaxRequests = writeMaxRequests;
        }
    }

    public static class Security {
        private Boolean maskAccountEnabled;

        public Boolean getMaskAccountEnabled() {
            return maskAccountEnabled;
        }

        public void setMaskAccountEnabled(Boolean maskAccountEnabled) {
            this.maskAccountEnabled = maskAccountEnabled;
        }
    }

    public static class Auth {
        private PasswordPolicy passwordPolicy = new PasswordPolicy();

        public PasswordPolicy getPasswordPolicy() {
            return passwordPolicy;
        }

        public void setPasswordPolicy(PasswordPolicy passwordPolicy) {
            this.passwordPolicy = passwordPolicy;
        }
    }

    public static class PasswordPolicy {
        private Integer minLength;
        private Boolean requireUppercase;
        private Boolean requireDigit;
        private Integer bcryptStrength;

        public Integer getMinLength() {
            return minLength;
        }

        public void setMinLength(Integer minLength) {
            this.minLength = minLength;
        }

        public Boolean getRequireUppercase() {
            return requireUppercase;
        }

        public void setRequireUppercase(Boolean requireUppercase) {
            this.requireUppercase = requireUppercase;
        }

        public Boolean getRequireDigit() {
            return requireDigit;
        }

        public void setRequireDigit(Boolean requireDigit) {
            this.requireDigit = requireDigit;
        }

        public Integer getBcryptStrength() {
            return bcryptStrength;
        }

        public void setBcryptStrength(Integer bcryptStrength) {
            this.bcryptStrength = bcryptStrength;
        }
    }

    public static class Headers {
        private String authorization;
        private String authorizationPrefix;
        private String idempotencyKey;
        private String requestId;
        private String userRole;

        public String getAuthorization() {
            return authorization;
        }

        public void setAuthorization(String authorization) {
            this.authorization = authorization;
        }

        public String getAuthorizationPrefix() {
            return authorizationPrefix;
        }

        public void setAuthorizationPrefix(String authorizationPrefix) {
            this.authorizationPrefix = authorizationPrefix;
        }

        public String getIdempotencyKey() {
            return idempotencyKey;
        }

        public void setIdempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
        }

        public String getRequestId() {
            return requestId;
        }

        public void setRequestId(String requestId) {
            this.requestId = requestId;
        }

        public String getUserRole() {
            return userRole;
        }

        public void setUserRole(String userRole) {
            this.userRole = userRole;
        }
    }

    public static class Token {
        private String redisPrefix;
        private String refreshTokenPrefix;
        private Integer ttlHours;
        private Integer refreshTokenTtlHours;

        public String getRedisPrefix() {
            return redisPrefix;
        }

        public void setRedisPrefix(String redisPrefix) {
            this.redisPrefix = redisPrefix;
        }

        public String getRefreshTokenPrefix() {
            return refreshTokenPrefix;
        }

        public void setRefreshTokenPrefix(String refreshTokenPrefix) {
            this.refreshTokenPrefix = refreshTokenPrefix;
        }

        public Integer getTtlHours() {
            return ttlHours;
        }

        public void setTtlHours(Integer ttlHours) {
            this.ttlHours = ttlHours;
        }

        public Integer getRefreshTokenTtlHours() {
            return refreshTokenTtlHours;
        }

        public void setRefreshTokenTtlHours(Integer refreshTokenTtlHours) {
            this.refreshTokenTtlHours = refreshTokenTtlHours;
        }
    }

    public static class Idempotency {
        private String redisPrefix;
        private Integer ttlHours;

        public String getRedisPrefix() {
            return redisPrefix;
        }

        public void setRedisPrefix(String redisPrefix) {
            this.redisPrefix = redisPrefix;
        }

        public Integer getTtlHours() {
            return ttlHours;
        }

        public void setTtlHours(Integer ttlHours) {
            this.ttlHours = ttlHours;
        }
    }

    public static class Lock {
        private String grabKeyPrefix;
        private Integer waitSeconds;
        private Integer leaseSeconds;

        public String getGrabKeyPrefix() {
            return grabKeyPrefix;
        }

        public void setGrabKeyPrefix(String grabKeyPrefix) {
            this.grabKeyPrefix = grabKeyPrefix;
        }

        public Integer getWaitSeconds() {
            return waitSeconds;
        }

        public void setWaitSeconds(Integer waitSeconds) {
            this.waitSeconds = waitSeconds;
        }

        public Integer getLeaseSeconds() {
            return leaseSeconds;
        }

        public void setLeaseSeconds(Integer leaseSeconds) {
            this.leaseSeconds = leaseSeconds;
        }
    }

    public static class Mq {
        private String exchange;
        private String routingTimeoutDelay;
        private String routingTimeoutExec;
        private String queueTimeoutDelay;
        private String queueTimeoutExec;

        public String getExchange() {
            return exchange;
        }

        public void setExchange(String exchange) {
            this.exchange = exchange;
        }

        public String getRoutingTimeoutDelay() {
            return routingTimeoutDelay;
        }

        public void setRoutingTimeoutDelay(String routingTimeoutDelay) {
            this.routingTimeoutDelay = routingTimeoutDelay;
        }

        public String getRoutingTimeoutExec() {
            return routingTimeoutExec;
        }

        public void setRoutingTimeoutExec(String routingTimeoutExec) {
            this.routingTimeoutExec = routingTimeoutExec;
        }

        public String getQueueTimeoutDelay() {
            return queueTimeoutDelay;
        }

        public void setQueueTimeoutDelay(String queueTimeoutDelay) {
            this.queueTimeoutDelay = queueTimeoutDelay;
        }

        public String getQueueTimeoutExec() {
            return queueTimeoutExec;
        }

        public void setQueueTimeoutExec(String queueTimeoutExec) {
            this.queueTimeoutExec = queueTimeoutExec;
        }
    }

    public static class Task {
        private Integer listDefaultPageSize;
        private Integer listMaxPageSize;
        private Integer defaultReputationScore;
        private Double matchReputationWeight;
        private Double matchDistanceWeight;
        private Double distanceDecayPerKm;

        public Integer getListDefaultPageSize() {
            return listDefaultPageSize;
        }

        public void setListDefaultPageSize(Integer listDefaultPageSize) {
            this.listDefaultPageSize = listDefaultPageSize;
        }

        public Integer getListMaxPageSize() {
            return listMaxPageSize;
        }

        public void setListMaxPageSize(Integer listMaxPageSize) {
            this.listMaxPageSize = listMaxPageSize;
        }

        public Integer getDefaultReputationScore() {
            return defaultReputationScore;
        }

        public void setDefaultReputationScore(Integer defaultReputationScore) {
            this.defaultReputationScore = defaultReputationScore;
        }

        public Double getMatchReputationWeight() {
            return matchReputationWeight;
        }

        public void setMatchReputationWeight(Double matchReputationWeight) {
            this.matchReputationWeight = matchReputationWeight;
        }

        public Double getMatchDistanceWeight() {
            return matchDistanceWeight;
        }

        public void setMatchDistanceWeight(Double matchDistanceWeight) {
            this.matchDistanceWeight = matchDistanceWeight;
        }

        public Double getDistanceDecayPerKm() {
            return distanceDecayPerKm;
        }

        public void setDistanceDecayPerKm(Double distanceDecayPerKm) {
            this.distanceDecayPerKm = distanceDecayPerKm;
        }
    }
}