package io.github.mufengzz.yida.entity.component;

import lombok.Data;

/**
 * 基础文本值字段
 * 适用于有text和value两个String属性的字段类型
 */
@Data
public class BaseTextValueField {
    private String text;
    private String value;
}

