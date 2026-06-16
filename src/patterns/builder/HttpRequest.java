package patterns.builder;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class HttpRequest {
    private final String url;
    private final String method;
    private final Map<String, String> headers;
    private final String body;
    private final int timeout;

    private HttpRequest(Builder builder) {
        this.url = builder.url;
        this.method = builder.method;
        this.headers = Collections.unmodifiableMap(builder.headers);
        this.body = builder.body;
        this.timeout = builder.timeout;
    }

    @Override
    public String toString() {
        return method + " " + url + " (timeout=" + timeout + "s)"
                + "\nHeaders: " + headers
                + (body != null ? "\nBody: " + body : "");
    }

    public static class Builder {
        private final String url;
        private String method = "GET";
        private final Map<String, String> headers = new HashMap<>();
        private String body = null;
        private int timeout = 30;

        public Builder(String url) {
            if (url == null || url.isBlank())
                throw new IllegalStateException("URL não pode ser vazia.");
            this.url = url;
        }

        public Builder method(String method) {
            this.method = method;
            return this;
        }

        public Builder header(String key, String value) {
            headers.put(key, value);
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder timeout(int segundos) {
            this.timeout = segundos;
            return this;
        }

        public HttpRequest build() {
            return new HttpRequest(this);
        }
    }
}
