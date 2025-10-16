package io.github.mufengzz.yida.util;

import cn.hutool.extra.spring.SpringUtil;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasHeaders;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasRequest;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasResponse;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasResponseBody;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import io.github.mufengzz.yida.service.DingAccessTokenService;
import io.github.mufengzz.yida.service.DingClientService;
import org.springframework.beans.BeansException;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class YidaUtil implements ApplicationContextAware {

//    private static DingClientService clientService=SpringUtil.getBean("dingClientService");
//    private static DingAccessTokenService dingAccessTokenService= SpringUtil.getBean("dingAccessTokenService");
    private static DingClientService clientService;
    private static DingAccessTokenService dingAccessTokenService;

    /**
     * 钉钉数据标准请求体
     *
     * @param appToken 应用标识
     * @param systemToken 系统标识
     * @param formId 表单ID
     * @return 钉钉表单数据查询请求对象
     */
    private SearchFormDatasRequest dingStandardRequest(String appToken, String systemToken, String formId) {
        SearchFormDatasRequest searchFormDatasRequest = new SearchFormDatasRequest();
        searchFormDatasRequest.setAppType(appToken);
//        searchFormDatasRequest.setCreateFromTimeGMT();
//        searchFormDatasRequest.setCreateToTimeGMT();
//        searchFormDatasRequest.setCurrentPage(page);
        searchFormDatasRequest.setDynamicOrder("{\"gmt_create\":\"+\"}");
        searchFormDatasRequest.setFormUuid(formId);
        searchFormDatasRequest.setLanguage("zh_CN");
//        searchFormDatasRequest.setModifiedFromTimeGMT();
//        searchFormDatasRequest.setModifiedToTimeGMT();
//        searchFormDatasRequest.setOriginatorId();
//        searchFormDatasRequest.setPageSize(size);
//        searchFormDatasRequest.setSearchFieldJson();
        searchFormDatasRequest.setSystemToken(systemToken);
        searchFormDatasRequest.setUserId("19155");
        return searchFormDatasRequest;
    }
    /**
     * 查询钉钉表单数据
     * @param searchFormDatasRequest
     * @return
     */
    public static SearchFormDatasResponseBody queryTableData(SearchFormDatasRequest searchFormDatasRequest) {
        SearchFormDatasResponseBody data = null;
        com.aliyun.dingtalkyida_1_0.Client client = clientService.yidaClient();
        SearchFormDatasHeaders searchFormDatasHeaders = new SearchFormDatasHeaders();
        searchFormDatasHeaders.xAcsDingtalkAccessToken = dingAccessTokenService.getDingAccessToken();
//        SearchFormDatasRequest searchFormDatasRequest = new SearchFormDatasRequest()
//                .setAppType("APP_UFGCAGEO7WPJ5TN8ALIM")
//                .setSystemToken("3L966J71LMY22HUT6PBMA8SPWWWS2XM05GO6L2")
//                .setUserId("19155")
//                .setLanguage("zh_CN")
//                .setFormUuid("FORM-QQ866JB19JB7X5SXC487K7ZLAAW02DJBFUSCL0")
//                .setSearchFieldJson("{\"textField_jcr0069m\":\"danhang\",\"textareaField_jcr0069n\":\"duohang\",\"numberField_jcr0069o\":[\"1\",\"10\"],\"radioField_jcr0069p\":\"选项一\",\"selectField_jcr0069q\":\"选项一\",\"checkboxField_jcr0069r\":[\"选项二\"],\"multiSelectField_jcr0069s\":[\"选项二\",\"选项三\"],\"dateField_jcr0069t\":[1514736000000,1517414399000],\"cascadeDate_jcr0069u\":[[1514736000000,1517414399000],[1514736000000,1517414399000]],\"employeeField_jcr0069x\":[\"xxxxx\"],\"citySelectField_jcr0069y\":[\"110000\",\"110100\",\"110101\"],\"departmentField_jcr0069z\":1123456,\"cascadeSelectField_jcr006a0\":[\"part\",\"part_b\"],\"tableField_jcr006a1\":\"明细数据\"}")
//                .setCurrentPage(1)
//                .setPageSize(10)
//                .setOriginatorId("1731111122223332")
//                .setCreateFromTimeGMT("2018-01-01")
//                .setCreateToTimeGMT("2018-02-01")
//                .setModifiedFromTimeGMT("2018-01-01")
//                .setModifiedToTimeGMT("2018-02-01")
//                .setDynamicOrder("{\"textField_lfbv1t4b\":\"-\"}")
        ;
        try {
            SearchFormDatasResponse searchFormDatasResponse = client.searchFormDatasWithOptions(searchFormDatasRequest, searchFormDatasHeaders, new RuntimeOptions());
            data = searchFormDatasResponse.getBody();


//            System.out.println(data);
//            String instanceValue = data.get(0).getInstanceValue();
//            List<Map> list = JSONUtil.toList(instanceValue, Map.class);
//            collect = list.stream().map(d -> (String) (d.get("fieldId"))).collect(Collectors.toList());
//            System.out.println(collect);
        } catch (TeaException err) {
            err.printStackTrace();
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
            }

        } catch (Exception _err) {
            _err.printStackTrace();
            throw new RuntimeException(_err);
//            _err.printStackTrace();
//            TeaException err = new TeaException(_err.getMessage(), _err);
//            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
//                // err 中含有 code 和 message 属性，可帮助开发定位问题
//            }

        }
        return data;
    }



    public static String getJavaTypeName(String componentType){
        // 如果传入为空，直接返回
        if (componentType == null || componentType.isEmpty()) {
            return componentType;
        }
        
        // 判断是否属于 BaseStringValueField (只有 String value 属性)
        if ("CC_ChineseIdField".equals(componentType) ||
            "TextField".equals(componentType) ||
            "DigitalSignatureField".equals(componentType) ||
            "TextareaField".equals(componentType) ||
            "EditorField".equals(componentType) ||
            "RateField".equals(componentType) ||
            "CC_PhoneNumberField".equals(componentType) ||
            "NumberField".equals(componentType) ||
            "SerialNumberField".equals(componentType)) {
            return "BaseStringValueField";
        }
        
        // 判断是否属于 BaseListStringValueField (只有 List<String> value 属性)
        if ("CheckboxField".equals(componentType) ||
            "MultiSelectField".equals(componentType)) {
            return "BaseListStringValueField";
        }
        
        // 判断是否属于 BaseTextValueField (有 text 和 value 属性)
        if ("RadioField".equals(componentType) ||
            "SelectField".equals(componentType)) {
            return "BaseTextValueField";
        }
        
        // 判断是否属于 BaseFileField (文件相关的6个属性)
        if ("AttachmentField".equals(componentType) ||
            "ImageField".equals(componentType)) {
            return "BaseFileField";
        }
        
        // 默认返回原类名
        return componentType;
    }
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        dingAccessTokenService=  applicationContext.getBean(DingAccessTokenService.class);
        clientService=  applicationContext.getBean(DingClientService.class);
    }

}
