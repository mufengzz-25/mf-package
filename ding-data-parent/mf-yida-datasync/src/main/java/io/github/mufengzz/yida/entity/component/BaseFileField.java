package io.github.mufengzz.yida.entity.component;

import lombok.Data;

/**
 * 基础文件字段
 * 适用于附件和图片等文件类型的字段
 */
@Data
public class BaseFileField {
    private String previewUrl;
    private Long size;
    private String name;
    private String downloadUrl;
    private String fileUuid;
    private String url;
}

