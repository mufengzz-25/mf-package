package top.mf.generator.domain.bo;

import javax.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class GenCodeBo {
    /**
     * 表id
     */
    @NotNull
    private Long tableId;
    /**
     * 模块路径
     */
    private String modulePath;
    /**
     * 前端路径
     */
    private String frontEndPath;
    /**
     * 是否执行sql
     */
    private boolean hasSqlExecute;
    /**
     * 模板列表
     */
    private Long templateId;
    /**
     * 是否更新实体类
     */
    private boolean hasUpdate;

}
