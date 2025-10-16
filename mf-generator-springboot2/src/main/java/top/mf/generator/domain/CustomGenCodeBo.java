package top.mf.generator.domain;

import javax.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CustomGenCodeBo {
    /**
     * 表id
     */
    @NotNull
    private Long tableId;
    /**
     * 后端包路径
     */
    private String packagePath;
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
    private List<String> templateList;
}
