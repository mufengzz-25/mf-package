package top.mf.ding.config;

import cn.hutool.core.net.NetUtil;
import com.baomidou.mybatisplus.core.incrementer.DefaultIdentifierGenerator;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DingConfig {
    /**
     * 使用网卡信息绑定雪花生成器
     * 防止集群雪花ID重复
     */
    @Bean("defaultIdGenerator")
    @ConditionalOnMissingBean(IdentifierGenerator.class)
    public IdentifierGenerator defaultIdGenerator() {
        return new DefaultIdentifierGenerator(NetUtil.getLocalhost());
    }
}
