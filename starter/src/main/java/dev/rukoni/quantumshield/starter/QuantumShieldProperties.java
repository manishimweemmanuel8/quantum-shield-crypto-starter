package dev.emma.quantumshield.starter;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("quantum-shield")
public class QuantumShieldProperties {

    private Kms kms = new Kms();
    private Cache cache = new Cache();
    private boolean metricsEnabled = true;
    private boolean actuatorEnabled = true;

    public Kms getKms() { return kms; }
    public void setKms(Kms kms) { this.kms = kms; }
    public Cache getCache() { return cache; }
    public void setCache(Cache cache) { this.cache = cache; }
    public boolean isMetricsEnabled() { return metricsEnabled; }
    public void setMetricsEnabled(boolean metricsEnabled) { this.metricsEnabled = metricsEnabled; }
    public boolean isActuatorEnabled() { return actuatorEnabled; }
    public void setActuatorEnabled(boolean actuatorEnabled) { this.actuatorEnabled = actuatorEnabled; }

    public static class Kms {
        /** vault | inmemory */
        private String provider = "inmemory";
        private Vault vault = new Vault();

        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }
        public Vault getVault() { return vault; }
        public void setVault(Vault vault) { this.vault = vault; }

        public static class Vault {
            private String uri;
            private String token;
            private String transitMount = "transit";
            private String keyName = "quantum-shield";

            public String getUri() { return uri; }
            public void setUri(String uri) { this.uri = uri; }
            public String getToken() { return token; }
            public void setToken(String token) { this.token = token; }
            public String getTransitMount() { return transitMount; }
            public void setTransitMount(String transitMount) { this.transitMount = transitMount; }
            public String getKeyName() { return keyName; }
            public void setKeyName(String keyName) { this.keyName = keyName; }
        }
    }

    public static class Cache {
        private Duration ttl = Duration.ofMinutes(5);
        private long maxStreams = 10_000;

        public Duration getTtl() { return ttl; }
        public void setTtl(Duration ttl) { this.ttl = ttl; }
        public long getMaxStreams() { return maxStreams; }
        public void setMaxStreams(long maxStreams) { this.maxStreams = maxStreams; }
    }
}
