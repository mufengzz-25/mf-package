package io.github.mufengzz.yida.util;

import io.github.mufengzz.yida.entity.component.*;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
@Getter
public class YidaConstantUtil {

    /**
     * 组件名称到组件类型的映射
     */
    public static final Map<String, String> COMPONENT_TYPE_MAP = new HashMap<>();

    /**
     * 组件名称到组件Class的映射
     */
    public static final Map<String, Class<?>> COMPONENT_CLASS_MAP = new HashMap<>();



    static {
        // 初始化所有非Base开头的组件类型映射
        COMPONENT_TYPE_MAP.put("TableField", "TableField");
        COMPONENT_TYPE_MAP.put("LocationField", "LocationField");
        COMPONENT_TYPE_MAP.put("AttachmentField", "AttachmentField");
        COMPONENT_TYPE_MAP.put("ImageField", "ImageField");
        COMPONENT_TYPE_MAP.put("AssociationFormField", "AssociationFormField");
        COMPONENT_TYPE_MAP.put("CC_ChineseIdField", "CC_ChineseIdField");
        COMPONENT_TYPE_MAP.put("CheckboxField", "CheckboxField");
        COMPONENT_TYPE_MAP.put("RadioField", "RadioField");
        COMPONENT_TYPE_MAP.put("TextField", "TextField");
        COMPONENT_TYPE_MAP.put("AddressField", "AddressField");
        COMPONENT_TYPE_MAP.put("DigitalSignatureField", "DigitalSignatureField");
        COMPONENT_TYPE_MAP.put("EmployeeField", "EmployeeField");
        COMPONENT_TYPE_MAP.put("TextareaField", "TextareaField");
        COMPONENT_TYPE_MAP.put("CascadeDateField", "CascadeDateField");
        COMPONENT_TYPE_MAP.put("EditorField", "EditorField");
        COMPONENT_TYPE_MAP.put("RateField", "RateField");
        COMPONENT_TYPE_MAP.put("CascadeSelectField", "CascadeSelectField");
        COMPONENT_TYPE_MAP.put("CountrySelectField", "CountrySelectField");
        COMPONENT_TYPE_MAP.put("MultiSelectField", "MultiSelectField");
        COMPONENT_TYPE_MAP.put("DepartmentSelectField", "DepartmentSelectField");
        COMPONENT_TYPE_MAP.put("CC_PhoneNumberField", "CC_PhoneNumberField");
        COMPONENT_TYPE_MAP.put("NumberField", "NumberField");
        COMPONENT_TYPE_MAP.put("SelectField", "SelectField");
        COMPONENT_TYPE_MAP.put("SerialNumberField", "SerialNumberField");
        COMPONENT_TYPE_MAP.put("DateField", "DateField");

        // 初始化所有非Base开头的组件Class映射
        COMPONENT_CLASS_MAP.put("TableField", TableField.class);
        COMPONENT_CLASS_MAP.put("LocationField", LocationField.class);
        COMPONENT_CLASS_MAP.put("AttachmentField", AttachmentField.class);
        COMPONENT_CLASS_MAP.put("ImageField", ImageField.class);
        COMPONENT_CLASS_MAP.put("AssociationFormField", AssociationFormField.class);
        COMPONENT_CLASS_MAP.put("CC_ChineseIdField", CC_ChineseIdField.class);
        COMPONENT_CLASS_MAP.put("CheckboxField", CheckboxField.class);
        COMPONENT_CLASS_MAP.put("RadioField", RadioField.class);
        COMPONENT_CLASS_MAP.put("TextField", TextField.class);
        COMPONENT_CLASS_MAP.put("AddressField", AddressField.class);
        COMPONENT_CLASS_MAP.put("DigitalSignatureField", DigitalSignatureField.class);
        COMPONENT_CLASS_MAP.put("EmployeeField", EmployeeField.class);
        COMPONENT_CLASS_MAP.put("TextareaField", TextareaField.class);
        COMPONENT_CLASS_MAP.put("CascadeDateField", CascadeDateField.class);
        COMPONENT_CLASS_MAP.put("EditorField", EditorField.class);
        COMPONENT_CLASS_MAP.put("RateField", RateField.class);
        COMPONENT_CLASS_MAP.put("CascadeSelectField", CascadeSelectField.class);
        COMPONENT_CLASS_MAP.put("CountrySelectField", CountrySelectField.class);
        COMPONENT_CLASS_MAP.put("MultiSelectField", MultiSelectField.class);
        COMPONENT_CLASS_MAP.put("DepartmentSelectField", DepartmentSelectField.class);
        COMPONENT_CLASS_MAP.put("CC_PhoneNumberField", CC_PhoneNumberField.class);
        COMPONENT_CLASS_MAP.put("NumberField", NumberField.class);
        COMPONENT_CLASS_MAP.put("SelectField", SelectField.class);
        COMPONENT_CLASS_MAP.put("SerialNumberField", SerialNumberField.class);
        COMPONENT_CLASS_MAP.put("DateField", DateField.class);
    }



}
