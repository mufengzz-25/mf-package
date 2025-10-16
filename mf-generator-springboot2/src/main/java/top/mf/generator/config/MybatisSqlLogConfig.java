package top.mf.generator.config;

import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import org.apache.ibatis.plugin.Interceptor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisSqlLogConfig {

    @Bean
    public Interceptor sqlLoggingInterceptor() {
        return new SqlLoggingInterceptor();
    }

    @Bean
    public ConfigurationCustomizer mybatisConfigurationCustomizer(Interceptor sqlLoggingInterceptor) {
        return configuration -> configuration.addInterceptor(sqlLoggingInterceptor);
    }
}


