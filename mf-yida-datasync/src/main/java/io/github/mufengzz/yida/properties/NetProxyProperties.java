package io.github.mufengzz.yida.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("mf.yidasync")
@Data
public class NetProxyProperties {

    /**
     * 用户名
     */
  private String username ;
  private String password ;
  private String host ;
  private String port ;



}
