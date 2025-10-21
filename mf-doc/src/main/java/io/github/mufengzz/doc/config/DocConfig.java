package io.github.mufengzz.doc.config;

import io.github.mufengzz.doc.controller.DocController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
//import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * sa-token 配置
 *
 * @author Lion Li
 */
@Slf4j
@ComponentScan("io.github.mufengzz.doc")
public class DocConfig  {


    @Bean
    @ConditionalOnMissingBean
    public DocController getDocController() {
        return new DocController();
    }

}
