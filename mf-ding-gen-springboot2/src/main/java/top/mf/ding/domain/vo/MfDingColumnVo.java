package top.mf.ding.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import top.mf.ding.domain.MfDingColumn;

import java.io.Serializable;

/**
 * 字段信息视图对象 mf_ding_column
 *
 * @author Lion Li
 * @date Mon Oct 13 11:13:36 CST 2025
 */
@Data
@AutoMapper(target = MfDingColumn.class)
public class MfDingColumnVo implements Serializable {

    private static final long serialVersionUID = 1L;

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