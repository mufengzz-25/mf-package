package top.mf.generator.domain.bo;


import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.web.multipart.MultipartFile;
import top.mf.generator.domain.BaseEntity;

/**
 * 代码生成器模板配置业务对象 gen_template
 *
 * @author Lion Li
 * @date 2025-09-23
 */
@Data
@EqualsAndHashCode(callSuper = true)
//@AutoMapper(target = GenTemplate.class, reverseConvertGenerate = false)
public class GenTemplateBo extends BaseEntity {

    /**
     * ID
     */
    private Long id;

    /**
     * 模版英文名
     */
    private String templateEn;

    /**
     * 模版中文名
     */
    private String templateCh;

    /**
     * 文件二进制
     */
    private String templateFile;

    /**
     * 数据类型:前端,后端,数据库菜单
     */
    private String dataType;

    /**
     * 代码路径支持{}占位
     */
    private String codePath;

    /**
     * 是否是实实体类
     */
    private Boolean hasEntity;

    /**
     * 实体类模版
     */
    private String entityFieldTemplate;
    /**
     * 原始文件名
     */
    private String originFileName;
    /**
     * 第二类型
     */
    private String secondType;
    /**
     *代码路径前缀类型:基于模块，基于包
     */
    private String codePathPreType;
}
