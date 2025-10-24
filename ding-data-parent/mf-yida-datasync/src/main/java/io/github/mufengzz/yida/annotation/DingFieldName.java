package io.github.mufengzz.yida.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Classname: DingFiledName
 * Package: com.example.springbase.yidageneratorfile
 * Description:
 *
 * @author gj
 * Create 2024/11/22 18:14
 * Version 1.0
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface DingFieldName {
    String value() default "";


}
