package io.github.mufengzz.yida.service.impl;

import cn.hutool.core.util.StrUtil;
import io.github.mufengzz.yida.properties.NetProxyProperties;
import io.github.mufengzz.yida.service.NetProxyService;

import javax.annotation.Resource;

public class DefaultNetProxyServiceImpl implements NetProxyService {
    @Resource
    NetProxyProperties netProxyProperties;

    public String getHttpNetProxy() {

        String netProxy ;
        if (StrUtil.isBlank(netProxyProperties.getUsername())|| StrUtil.isBlank(netProxyProperties.getPassword())){
            netProxy= StrUtil.format("http://{}:{}@{}:{}",netProxyProperties.getUsername(),netProxyProperties.getPassword(), netProxyProperties.getHost(), netProxyProperties.getPort());
        }else {
            netProxy=   StrUtil.format("http://{}:{}", netProxyProperties.getHost(), netProxyProperties.getPort());
        }

        return netProxy;
    }

    public String getHttpsNetProxy() {
        if (StrUtil.isBlank(netProxyProperties.getHost())|| StrUtil.isBlank(netProxyProperties.getPort())){
            return null;
        }
        String netProxy ;
        if (StrUtil.isBlank(netProxyProperties.getUsername())|| StrUtil.isBlank(netProxyProperties.getPassword())){
            netProxy= StrUtil.format("https://{}:{}@{}:{}",netProxyProperties.getUsername(),netProxyProperties.getPassword(), netProxyProperties.getHost(), netProxyProperties.getPort());
        }else {
            netProxy=   StrUtil.format("https://{}:{}", netProxyProperties.getHost(), netProxyProperties.getPort());
        }

        return netProxy;
    }

}
