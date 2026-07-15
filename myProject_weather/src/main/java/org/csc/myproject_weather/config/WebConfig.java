package org.csc.myproject_weather.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.net.ssl.*;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.zip.GZIPInputStream;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "OPTIONS")
                .maxAge(3600);
    }

    @Bean
    public RestTemplate restTemplate() throws NoSuchAlgorithmException, KeyManagementException {
        TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] x509Certificates, String s) {}
                    @Override
                    public void checkServerTrusted(X509Certificate[] x509Certificates, String s) {}
                    @Override
                    public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                }
        };
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
        HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
        HostnameVerifier allHostsValid = (hostname, session) -> true;
        HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);

        RestTemplate restTemplate = new RestTemplate(factory);
        restTemplate.setInterceptors(Collections.singletonList(new GzipInterceptor()));
        return restTemplate;
    }

    // 修复：正确接口方法签名
    public static class GzipInterceptor implements ClientHttpRequestInterceptor {
        @Override
        public ClientHttpResponse intercept(HttpRequest request,
                                            byte[] body,
                                            org.springframework.http.client.ClientHttpRequestExecution execution) throws IOException {
            request.getHeaders().set("Accept-Encoding", "gzip");
            ClientHttpResponse response = execution.execute(request, body);
            String encode = response.getHeaders().getFirst("Content-Encoding");
            if ("gzip".equalsIgnoreCase(encode)) {
                return new GzipDecompressWrapper(response);
            }
            return response;
        }
    }

    public static class GzipDecompressWrapper implements ClientHttpResponse {
        private final ClientHttpResponse source;
        private GZIPInputStream gzipStream;

        public GzipDecompressWrapper(ClientHttpResponse source) {
            this.source = source;
        }

        @Override
        public java.io.InputStream getBody() throws IOException {
            if (gzipStream == null) {
                gzipStream = new GZIPInputStream(source.getBody());
            }
            return gzipStream;
        }

        @Override
        public org.springframework.http.HttpHeaders getHeaders() {
            org.springframework.http.HttpHeaders headers = source.getHeaders();
            headers.remove("Content-Encoding");
            headers.remove("Content-Length");
            return headers;
        }

        @Override
        public org.springframework.http.HttpStatus getStatusCode() throws IOException {
            return source.getStatusCode();
        }

        @Override
        public int getRawStatusCode() throws IOException {
            return source.getRawStatusCode();
        }

        @Override
        public String getStatusText() throws IOException {
            return source.getStatusText();
        }

        @Override
        public void close() {
            try {
                if (gzipStream != null) gzipStream.close();
            } catch (IOException e) {}
            source.close();
        }
    }
}