package io.github.mufengzz.yida.config;

import io.github.mufengzz.yida.properties.DingProperties;
import io.github.mufengzz.yida.service.DingAccessTokenService;
import io.github.mufengzz.yida.service.DingClientService;
import io.github.mufengzz.yida.service.NetProxyService;
import io.github.mufengzz.yida.service.impl.DefaultDingAccessTokenServiceImpl;
import io.github.mufengzz.yida.service.impl.DefaultDingClientServiceImpl;
import io.github.mufengzz.yida.service.impl.DefaultNetProxyServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;
@Configuration
public class DingSyncConfig {
    @Resource
    private DingProperties dingSyncProperties;
    @Bean
    @ConditionalOnMissingBean
    public NetProxyService getNetProxyService() {
      return   new DefaultNetProxyServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public DingClientService getDingClientService() {
        return new DefaultDingClientServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public DingAccessTokenService getDingAccessTokenService() {
       return new DefaultDingAccessTokenServiceImpl();
    }


}
