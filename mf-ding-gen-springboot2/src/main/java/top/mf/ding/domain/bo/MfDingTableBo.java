package top.mf.ding.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;
import top.mf.ding.domain.BaseEntity;
import top.mf.ding.domain.vo.MfDingTableVo;


/**
 * 字段信息业务对象 mf_ding_table
 *
 * @author Lion Li
 * @date Sun Oct 12 15:16:53 CST 2025
 */

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = MfDingTableVo.class, reverseConvertGenerate = false)
public class MfDingTableBo extends BaseEntity {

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