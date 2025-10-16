package top.mf.generator.domain.dto;

import lombok.Data;
import top.mf.generator.domain.GenTemplate;

@Data
public class GenTemplateDto extends GenTemplate {
    /**
     * 代码字符串
     */
    private String codeStr;
}
