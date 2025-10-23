package io.github.mufengzz.dingui;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@ConditionalOnClass(WebMvcConfigurer.class)
public class DingUiAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "dingUiWebMvcConfigurer")
    public WebMvcConfigurer dingUiWebMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addViewControllers(ViewControllerRegistry registry) {
                registry.addViewController("/ding-ui").setViewName("forward:/ding-ui/");
                registry.addViewController("/ding-ui/").setViewName("forward:/ding-ui/index.html");
            }

            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/ding-ui/**").addResourceLocations("classpath:/static/");
            }
        };
    }
}


