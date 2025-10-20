package org.example.test;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;
import com.aliyun.dingtalkyida_1_0.models.*;
import com.aliyun.dingtalkyida_2_0.models.GetFormComponentAliasListResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import io.github.mufengzz.yida.service.DingAccessTokenService;
import io.github.mufengzz.yida.service.DingClientService;
import io.github.mufengzz.yida.service.impl.YidaDataSyncServiceImpl;
import io.github.mufengzz.yida.util.YidaUtil;
import lombok.extern.slf4j.Slf4j;
import org.example.ExampleApplication;
import org.example.entity.AllComponentDto;
import org.example.entity.test.AllComponentSimpleDto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.List;

@SpringBootTest(classes = ExampleApplication.class)
@Slf4j
public class Test1 {

    @Resource
    DingClientService dingClientService;
    @Resource
    DingAccessTokenService dingAccessTokenService;



    @Test
    public void test3(){
        String appToken = "APP_J6VJ5TUE60FJ68H7B3BE";
        String systemToken = "IT5662C13MEE5E5TFT604B3OHOUU3EDKZDVML5D";
        String formUuid = "FORM-1C57A4CDB7CE4C0CA1222D2918CF8E88L69U";
        com.aliyun.dingtalkyida_2_0.Client client = dingClientService.yida2Client();

        com.aliyun.dingtalkyida_2_0.models.GetFormComponentAliasListHeaders getFormComponentAliasListHeaders = new com.aliyun.dingtalkyida_2_0.models.GetFormComponentAliasListHeaders();
        getFormComponentAliasListHeaders.xAcsDingtalkAccessToken = dingAccessTokenService.getDingAccessToken();
        com.aliyun.dingtalkyida_2_0.models.GetFormComponentAliasListRequest getFormComponentAliasListRequest = new com.aliyun.dingtalkyida_2_0.models.GetFormComponentAliasListRequest()
                .setSystemToken("IT5662C13MEE5E5TFT604B3OHOUU3EDKZDVML5D")
                .setUserId("19155")
                .setLanguage("zh_CN");
//                .setVersion(1L);
        try {
            GetFormComponentAliasListResponse formComponentAliasList = client.getFormComponentAliasList(appToken, formUuid, getFormComponentAliasListRequest);
            GetFormComponentAliasListResponse result = client.getFormComponentAliasListWithOptions("APP_J6VJ5TUE60FJ68H7B3BE", "FORM-1C57A4CDB7CE4C0CA1222D2918CF8E88L69U", getFormComponentAliasListRequest, getFormComponentAliasListHeaders, new RuntimeOptions());
            System.out.println(result);
        }

         catch (Exception _err) {
            _err.printStackTrace();

        }
    }
    @Test

    public void test2() {


        com.aliyun.dingtalkyida_1_0.Client client = dingClientService.yidaClient();
        GetFormComponentDefinitionListHeaders getFormComponentDefinitionListHeaders = new GetFormComponentDefinitionListHeaders();
        getFormComponentDefinitionListHeaders.xAcsDingtalkAccessToken = dingAccessTokenService.getDingAccessToken();
        GetFormComponentDefinitionListRequest getFormComponentDefinitionListRequest = new GetFormComponentDefinitionListRequest()
                .setSystemToken("IT5662C13MEE5E5TFT604B3OHOUU3EDKZDVML5D")
                .setUserId("19155")
                .setLanguage("zh_CN");
        try {
            GetFormComponentDefinitionListResponse resource = client.getFormComponentDefinitionListWithOptions("APP_J6VJ5TUE60FJ68H7B3BE", "FORM-1C57A4CDB7CE4C0CA1222D2918CF8E88L69U", getFormComponentDefinitionListRequest, getFormComponentDefinitionListHeaders, new RuntimeOptions());
            System.out.println(resource.body);
        } catch (TeaException err) {
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
            }

        } catch (Exception _err) {
            TeaException err = new TeaException(_err.getMessage(), _err);
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
            }

        }
    }

    private void getclassInfo(Class clazz) {
        System.out.println(clazz.getName());

    }


    @Test
    public void test1() {
//        SearchFormDatasRequest searchFormDatasRequest = dingStandardRequest("APP_J6VJ5TUE60FJ68H7B3BE", "IT5662C13MEE5E5TFT604B3OHOUU3EDKZDVML5D", "FORM-1C57A4CDB7CE4C0CA1222D2918CF8E88L69U");
//        SearchFormDatasResponseBody searchFormDatasResponseBody = YidaUtil.queryTableData(searchFormDatasRequest);
        String s = FileUtil.readString("classPath:./test/test.json", "UTF-8");
        SearchFormDatasResponseBody searchFormDatasResponseBody = JSONUtil.toBean(s, SearchFormDatasResponseBody.class);
        List<AllComponentSimpleDto> allComponentSimpleDtos = YidaUtil.transformDataToSimpleEntity(searchFormDatasResponseBody, AllComponentSimpleDto.class);
//        List<AllComponentDto> dingTalkAllData = YidaDataSyncServiceImpl.transformDataToOriginalEntity(searchFormDatasResponseBody, AllComponentDto.class);
        System.out.println(searchFormDatasResponseBody);
    }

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
}
