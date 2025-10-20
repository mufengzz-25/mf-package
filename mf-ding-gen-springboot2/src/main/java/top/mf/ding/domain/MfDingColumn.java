package top.mf.ding.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import top.mf.ding.domain.BaseEntity;

/**
 * 字段信息对象 mf_ding_column
 *
 * @author Lion Li
 * @date Mon Oct 13 11:13:39 CST 2025
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mf_ding_column")
public class MfDingColumn extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 中文名
     */
    private String componentCh;
    /**
     * 主键ID
     */
    private String componentFieldId;
    /**
     * java属性名
     */
    private String javaFieldName;
    /**
     * 表单ID
     */
    private Long tableId;
    /**
     * 父ID
     */
    private Long parentId;
    /**
     * 是否选择
     */
    private Boolean hasSelect;
    /**
     * 建议类型
     */
    private String simpleType;

    /**
     * 原始类型
     */
    private String originType;



}