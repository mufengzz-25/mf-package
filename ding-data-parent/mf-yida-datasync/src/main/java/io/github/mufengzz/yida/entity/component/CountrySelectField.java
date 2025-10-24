package io.github.mufengzz.yida.entity.component;

import lombok.Data;
import java.util.List;

/**
 * 国家选择字段
 */
@Data
public class CountrySelectField {
    private List<CountryValue> value;

    @Data
    public static class CountryValue {
        private I18nText text;
        private String value;
    }

    @Data
    public static class I18nText {
        private String en_US;
        private String zh_CN;
        private String type;
    }
}

