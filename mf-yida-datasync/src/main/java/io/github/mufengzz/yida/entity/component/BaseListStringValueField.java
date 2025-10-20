package io.github.mufengzz.yida.entity.component;

import lombok.Data;
import java.util.List;

/**
 * 基础字符串列表值字段
 * 适用于只有一个List&lt;String&gt; value属性的字段类型
 */
@Data
public class BaseListStringValueField {
    private List<String> value;
}

