/**
  * Copyright 2024 bejson.com
  */
package io.github.mufengzz.yida.entity;
import cn.hutool.json.JSONObject;
import lombok.Data;

import java.util.List;

/**
 * 钉钉实例值数据传输对象
 * Auto-generated: 2024-09-12 14:31:42
 *
 * @author bejson.com (i@bejson.com)
 * @see <a href="http://www.bejson.com/java2pojo/">http://www.bejson.com/java2pojo/</a>
 */
@Data
public class DingInstanceValueDto {

    private String componentName;
    private String dataVersion;
    private String dateType;
    private JSONObject fieldData;
    private boolean fieldDataUpdated;
    private String fieldId;
    private String format;
    private String formatControls;
    private String listNum;
    private List<String> options;
    private String rowId;

}
