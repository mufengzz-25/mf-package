package io.github.mufengzz.yida.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
@Data
@AllArgsConstructor
public class DingPage< T> {
    public Integer total;
    private Integer pageSize;
    private Integer pageNum;
    private List<T> result;

}
