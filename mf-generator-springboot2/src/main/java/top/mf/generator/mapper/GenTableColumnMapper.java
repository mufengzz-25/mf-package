package top.mf.generator.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import top.mf.generator.domain.GenTableColumn;
import top.mf.generator.helper.BaseMapperPlus;

/**
 * 业务字段 数据层
 *
 * @author Lion Li
 */
@InterceptorIgnore(dataPermission = "true", tenantLine = "true")
public interface GenTableColumnMapper extends BaseMapperPlus<GenTableColumn, GenTableColumn> {

}
