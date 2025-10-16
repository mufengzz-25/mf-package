package top.mf.ding.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import top.mf.ding.domain.BaseEntity;

/**
 * 字段信息对象 mf_ding_table
 *
 * @author Lion Li
 * @date Sun Oct 12 15:16:57 CST 2025
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mf_ding_table")
public class MfDingTable extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 名称
     */
    private String tableName;
    /**
     * appkey
     */
    private String appKey;
    /**
     * appSecret
     */
    private String appSecret;
    /**
     * apptoken
     */
    private String appType;
    /**
     * systemToken
     */
    private String systemToken;
    /**
     * formId
     */
    private String formid;
    /**
     * 类名
     */
    private String className;


}