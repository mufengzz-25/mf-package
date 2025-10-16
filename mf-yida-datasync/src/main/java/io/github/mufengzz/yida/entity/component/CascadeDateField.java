package io.github.mufengzz.yida.entity.component;

import lombok.Data;

/**
 * 级联日期字段
 */
@Data
public class CascadeDateField {
    private Long endDate;
    private DateRange value;
    private Long startDate;

    @Data
    public static class DateRange {
        private Long endDate;
        private Long startDate;
    }
}

