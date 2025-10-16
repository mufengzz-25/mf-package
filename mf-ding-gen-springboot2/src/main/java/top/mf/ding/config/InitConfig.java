package top.mf.ding.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

@ComponentScan("top.mf.ding")
@MapperScan("top.mf.ding.mapper")
//@Component
public class InitConfig {

}
