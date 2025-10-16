package io.github.mufengzz.yida.entity.component;

import lombok.Data;
import java.util.List;

/**
 * 地址字段
 */
@Data
public class AddressField {
    private Address value;

    @Data
    public static class Address {
        private String address;
        private List<Long> regionIds;
        private List<RegionText> regionText;
    }

    @Data
    public static class RegionText {
        private String en_US;
        private String zh_CN;
    }
}

