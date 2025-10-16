package top.mf.generator.service;

import top.mf.generator.domain.bo.GenCodeBo;
import top.mf.generator.domain.dto.GenTemplateDto;
import top.mf.generator.domain.vo.GenTemplateVo;
import top.mf.generator.domain.bo.GenTemplateBo;
import top.mf.generator.domain.page.TableDataInfo;
import top.mf.generator.domain.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 代码生成器模板配置Service接口
 *
 * @author Lion Li
 * @date 2025-09-23
 */
public interface IGenTemplateService {
    /**
     * 检查文件是否存在
     * @param genCodeBo
     * @return
     */
    public Boolean checkFileExist(GenCodeBo genCodeBo);
    public GenTemplateDto genTemplateDto(GenCodeBo genCodeBo);
    /**
     * 查询代码生成器模板配置
     *
     * @param id 主键
     * @return 代码生成器模板配置
     */
    GenTemplateVo queryById(Long id);

    /**
     * 分页查询代码生成器模板配置列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 代码生成器模板配置分页列表
     */
    TableDataInfo<GenTemplateVo> queryPageList(GenTemplateBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的代码生成器模板配置列表
     *
     * @param bo 查询条件
     * @return 代码生成器模板配置列表
     */
    List<GenTemplateVo> queryList(GenTemplateBo bo);

    /**
     * 新增代码生成器模板配置
     *
     * @param bo 代码生成器模板配置
     * @return 是否新增成功
     */
    Boolean insertByBo(GenTemplateBo bo);

    /**
     * 修改代码生成器模板配置
     *
     * @param bo 代码生成器模板配置
     * @return 是否修改成功
     */
    Boolean updateByBo(GenTemplateBo bo);

    /**
     * 校验并批量删除代码生成器模板配置信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
