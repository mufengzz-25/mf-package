package io.github.mufengzz.yida.entity.component;

import lombok.Data;

/**
 * 图片字段
 */
@Data
public class ImageField {
    private String previewUrl;
    private Long size;
    private String name;
    private String downloadUrl;
    private String fileUuid;
    private String url;
}

