package com.example.demo.configuration;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProxyConfig {

    @Value("${proxy.enabled:false}")
    private boolean enabled;

    @Value("${proxy.host:}")
    private String host;

    @Value("${proxy.port:0}")
    private String port;

    @PostConstruct
    public void setupProxy() {
        if (enabled) {
            System.out.println("Setting proxy: " + host + ":" + port);
            System.setProperty("socksProxyHost", host);
            System.setProperty("socksProxyPort", port);
        } else {
            System.out.println("Proxy disabled");
        }
    }
}