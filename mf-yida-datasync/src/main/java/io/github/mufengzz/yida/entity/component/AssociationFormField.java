package io.github.mufengzz.yida.entity.component;

import lombok.Data;
import java.util.List;

/**
 * 关联表单字段
 */
@Data
public class AssociationFormField {
    private List<FormAssociation> value;

    @Data
    public static class FormAssociation {
        private String formType;
        private String formUuid;
        private String instanceId;
        private String subTitle;
        private String appType;
        private String title;
    }
}

