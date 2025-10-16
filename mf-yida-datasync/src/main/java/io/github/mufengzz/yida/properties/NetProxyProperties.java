package io.github.mufengzz.yida.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties("mf.net-proxy")
@Data
@Component
public class NetProxyProperties {

    /**
     * 用户名
     */
  private String username ;
  private String password ;
  private String host ;
  private String port ;



}
