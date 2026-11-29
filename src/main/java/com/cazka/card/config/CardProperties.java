package com.cazka.card.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cazka")
public class CardProperties {

    private final Security security = new Security();
    private final CardConfig card = new CardConfig();

    public Security getSecurity() {
        return security;
    }

    public CardConfig getCard() {
        return card;
    }

    public static class Security {

        private final Jwt jwt = new Jwt();

        public Jwt getJwt() {
            return jwt;
        }
    }

    public static class Jwt {

        private String issuer = "cazka-auth-service";
        private String publicKey;

        public String getIssuer() {
            return issuer;
        }

        public void setIssuer(String issuer) {
            this.issuer = issuer;
        }

        public String getPublicKey() {
            return publicKey;
        }

        public void setPublicKey(String publicKey) {
            this.publicKey = publicKey;
        }
    }

    public static class CardConfig {

        private long debounceSeconds = 3;
        private int defaultPageSize = 10;
        private int maxPageSize = 100;

        public long getDebounceSeconds() {
            return debounceSeconds;
        }

        public void setDebounceSeconds(long debounceSeconds) {
            this.debounceSeconds = debounceSeconds;
        }

        public int getDefaultPageSize() {
            return defaultPageSize;
        }

        public void setDefaultPageSize(int defaultPageSize) {
            this.defaultPageSize = defaultPageSize;
        }

        public int getMaxPageSize() {
            return maxPageSize;
        }

        public void setMaxPageSize(int maxPageSize) {
            this.maxPageSize = maxPageSize;
        }
    }
}
