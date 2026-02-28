package com.whatsappbot.config.configurer;

import lombok.NoArgsConstructor;
import okhttp3.Authenticator;
import okhttp3.Credentials;
import okhttp3.OkHttpClient;
import org.apache.commons.lang3.StringUtils;

import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.CredentialsProvider;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpHost;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.concurrent.TimeUnit;

@Configuration
@NoArgsConstructor
public class OkHttpConfigurer {

    @Value("${app.proxy.host}")
    private String host;

    @Value("${app.proxy.port}")
    private int port;

    @Value("${app.proxy.username}")
    private String username;

    @Value("${app.proxy.password}")
    private String password;

    private String getFixedHost() {
        return host.replace("http://", StringUtils.EMPTY);
    }

    public OkHttpClient getOkHttpClient() {
         Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(getFixedHost(), port));
        Authenticator proxyAuthenticator = (route, response) -> {
            String credential = Credentials.basic(username, password);
            return response.request().newBuilder()
                    .header("Proxy-Authorization", credential)
                    .build();
        };

        return new OkHttpClient.Builder()
                .proxy(proxy)
                .proxyAuthenticator(proxyAuthenticator)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
    }

    public  RestTemplate createRestTemplateWithProxy(){
        BasicCredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope(getFixedHost(), port),
                new UsernamePasswordCredentials(username,password.toCharArray()));

        HttpHost proxy = new HttpHost( "http",getFixedHost(), port);


        CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .setProxy(proxy)
                .build();

        HttpComponentsClientHttpRequestFactory requestFactory =
                new HttpComponentsClientHttpRequestFactory(httpClient);
        return new RestTemplate(requestFactory);
    }
}
