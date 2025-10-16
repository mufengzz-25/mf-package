package io.github.mufengzz.yida.entity.component;

import lombok.Data;
import java.util.List;

/**
 * 级联选择字段
 */
@Data
public class CascadeSelectField {
    private List<CascadeValue> value;

    @Data
    public static class CascadeValue {
        private String text;
        private String value;
    }
}

