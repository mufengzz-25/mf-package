package io.github.mufengzz.doc.config;

import io.github.mufengzz.doc.controller.DocController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * sa-token 配置
 *
 * @author Lion Li
 */
@Slf4j
@ComponentScan("io.github.mufengzz.doc")
public class DocConfig implements WebMvcConfigurer {


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置webjars静态资源路径，支持前端打包后的CSS和JS文件
        registry.addResourceHandler("/webjars/**")
            .addResourceLocations("classpath:/static/webjars/");

//        // 配置默认静态资源路径，确保所有静态资源都能访问
        registry.addResourceHandler("/**")
            .addResourceLocations("classpath:/static/");
    }
    @Bean
    @ConditionalOnMissingBean
    public DocController getDocController() {
        return new DocController();
    }

}
