package io.github.mufengzz.yida.entity.component;

import lombok.Data;

/**
 * 附件字段
 */
@Data
public class AttachmentField {
    private String previewUrl;
    private Long size;
    private String name;
    private String downloadUrl;
    private String fileUuid;
    private String url;
}

