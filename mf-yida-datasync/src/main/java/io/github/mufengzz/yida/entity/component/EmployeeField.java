package io.github.mufengzz.yida.entity.component;

import lombok.Data;
import java.util.List;

/**
 * 员工字段
 */
@Data
public class EmployeeField {
    private List<Employee> value;

    @Data
    public static class Employee {
        private String label;
        private String avatar;
        private String key;
    }
}

