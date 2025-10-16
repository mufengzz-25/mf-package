package io.github.mufengzz.yida.entity;
import lombok.Data;

import java.util.Date;

/**
 * Classname: DingBaseEntity
 * Package: com.example.springbase.yidageneratorfile
 * Description:
 *
 * @Author gj
 * @Create 2024/11/23 9:18
 * Version 1.0
 */
@Data
public class DingBaseEntity  {
    private String formInstanceId;
   private String dingCreatorUserId;
   private Date dingCreatedTime;
   private String dingModifyUserId;
   private Date dingModifyTime;


}
