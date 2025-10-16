package io.github.mufengzz.yida.entity.component;

import lombok.Data;

import java.util.List;

/**
 * 地理位置字段
 */
@Data
public class LocationField {
    // 空对象，未来可能扩展
    private String address;
    private String region;
    private double latitude;
    private double longitude;
    private List<Double> regionIds;
    private List<RegionText> regionText;

    @Data
    public static class RegionText {
        private String pureEn_US;
        private String en_US;
        private String zh_CN;
    }


}

