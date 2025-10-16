package io.github.mufengzz.yida.entity.component;

import lombok.Data;
import java.util.List;

/**
 * 部门选择字段
 */
@Data
public class DepartmentSelectField {
    private List<DepartmentValue> value;

    @Data
    public static class DepartmentValue {
        private I18nText text;
        private String value;
    }

    @Data
    public static class I18nText {
        private String pureEn_US;
        private String en_US;
        private String zh_CN;
        private String type;
        private String key;
    }
}

