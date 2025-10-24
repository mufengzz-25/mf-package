package io.github.mufengzz.yida.entity.component;

import lombok.Data;
import java.util.List;

/**
 * 表格字段
 */
@Data
public class TableField {
    private Integer totalCount;
    private List<List<Object>> value;
}

