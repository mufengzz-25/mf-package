package top.mf.ding.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;
import top.mf.ding.domain.BaseEntity;
import top.mf.ding.domain.MfDingColumn;

/**
 * 字段信息业务对象 mf_ding_column
 *
 * @author Lion Li
 * @date Mon Oct 13 11:13:35 CST 2025
 */

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = MfDingColumn.class)

public class MfDingColumnBo extends BaseEntity {

    /**
     * ID
     */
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
    private String tableId;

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