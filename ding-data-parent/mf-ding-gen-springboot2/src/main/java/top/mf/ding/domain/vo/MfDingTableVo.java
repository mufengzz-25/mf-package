package top.mf.ding.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import top.mf.ding.domain.MfDingTable;

import java.io.Serializable;

/**
 * 字段信息视图对象 mf_ding_table
 *
 * @author Lion Li
 * @date Sun Oct 12 15:16:56 CST 2025
 */
@Data
@AutoMapper(target = MfDingTable.class)
public class MfDingTableVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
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