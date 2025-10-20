package org.example.entity.test;


import io.github.mufengzz.yida.annotation.DingFieldName;
import io.github.mufengzz.yida.entity.DingBaseEntity;
import lombok.Data;
import io.github.mufengzz.yida.entity.component.*;

import java.util.List;
/**
* 全组件测试表单
*/
@Data
public class AllComponentSimpleDto extends DingBaseEntity {
    /**
     * 单行文本
     */
    @DingFieldName("textField_mgszl7rb")
    private String textField;
    /**
     * 多行文本
     */
    @DingFieldName("textareaField_mgszl7rc")
    private String textareaField;
    /**
     * 数值
     */
    @DingFieldName("numberField_mgszl7rd")
    private String numberField;
    /**
     * 评分
     */
    @DingFieldName("rateField_mgszl7re")
    private String rateField;
    /**
     * 单选
    *<p>
    * 选项一,选项二,选项三
    *</p>
     */
    @DingFieldName("radioField_mgszl7rf")
    private RadioField radioField;
    /**
     * 复选
    *<p>
    * 选项一,选项二,选项三
    *</p>
     */
    @DingFieldName("checkboxField_mgszl7rg")
    private List<String> checkboxField;
    /**
     * 成员
     */
    @DingFieldName("employeeField_mgszl7rh")
    private EmployeeField userField;
    /**
     * 日期
     */
    @DingFieldName("dateField_mgszl7ri")
    private Long dateField;
    /**
     * 日期区间
     */
    @DingFieldName("cascadeDateField_mgszl7rj")
    private CascadeDateField dateRangeField;
    /**
     * 图片上传
     */
    @DingFieldName("imageField_mgszl7rk")
    private ImageField imageField;
    /**
     * 附件
     */
    @DingFieldName("attachmentField_mgszl7rl")
    private AttachmentField attachmentField;
    /**
     * 子表单
     */
    @DingFieldName("tableField_mgszl7rm")
    private List<SubFormField> subFormField;
    /**
     * 下拉单选
    *<p>
    * 选项一,选项二,选项三
    *</p>
     */
    @DingFieldName("selectField_mgszl7rr")
    private SelectField selectField;
    /**
     * 下拉复选
    *<p>
    * 选项一,选项二,选项三
    *</p>
     */
    @DingFieldName("multiSelectField_mgszl7rs")
    private List<String> multiSelectField;
    /**
     * 部门
     */
    @DingFieldName("departmentSelectField_mgszl7rt")
    private DepartmentSelectField deptField;
    /**
     * 流水号
     */
    @DingFieldName("serialNumberField_mgszl7ru")
    private String serialNoField;
    /**
     * 关联表单
     */
    @DingFieldName("associationFormField_mgszl7rv")
    private AssociationFormField relatedFormField;
    /**
     * 地址
     */
    @DingFieldName("addressField_mgszl7rx")
    private AddressField addressField;
    /**
     * 国家/地区
     */
    @DingFieldName("countrySelectField_mgszl7ry")
    private CountrySelectField countryRegionField;
    /**
     * 定位
     */
    @DingFieldName("locationField_mgszl7rz")
    private LocationField locationField;
    /**
     * 级联选择
    *<p>
    * part,product
    *</p>
     */
    @DingFieldName("cascadeSelectField_mgszl7s0")
    private CascadeSelectField cascaderField;
    /**
     * 手写签名
     */
    @DingFieldName("digitalSignatureField_mgszl7s1")
    private String signatureField;
    /**
     * 富文本
     */
    @DingFieldName("editorField_mgszl7s3")
    private String richTextField;
    /**
     * 富文本
     */
    @DingFieldName("ccChineseIdField_mgszl7rn")
    private String personId;
    /**
     * 富文本
     */
    @DingFieldName("ccPhoneNumberField_mgszl7ro")
    private String phoneId;
    /**
    * 子表单
    */
    @Data
    public static class SubFormField {
        /**
         * 单行文本
         */
        @DingFieldName("textField_mgszl7rp")
        private String textField;
        /**
         * 多行文本
         */
        @DingFieldName("textareaField_mgszl7rq")
        private String textareaField;
    }

}
