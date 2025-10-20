package org.example.test;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.aliyun.dingtalkyida_1_0.models.*;
import com.aliyun.dingtalkyida_2_0.models.GetFormComponentAliasListResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@SpringBootTest(classes = ExampleApplication.class)
@Slf4j
public class Test1 {

    @Resource
    DingClientService dingClientService;
    @Resource
    DingAccessTokenService dingAccessTokenService;


    @Test
    public void test() throws Exception {
        String appToken = "APP_J6VJ5TUE60FJ68H7B3BE";
        String systemToken = "IT5662C13MEE5E5TFT604B3OHOUU3EDKZDVML5D";
        String formId = "FORM-1C57A4CDB7CE4C0CA1222D2918CF8E88L69U";
        fixtureCheckInsert(appToken, systemToken, formId,new Date(0L), AllComponentSimpleDto.class, dingTalkAllData -> {
            List<AllComponentSimpleDto> dingTalkAllData1 = dingTalkAllData;
            System.out.println(dingTalkAllData);


        });
    }

    public <T> void fixtureCheckInsert(String appToken, String systemToken, String formId,Date startModifyTime, Class<T> classes,
                                              Consumer<List<T>> consumer) {
        SearchFormDatasRequest searchFormDatasRequest = dingStandardRequest(appToken, systemToken, formId);
        SearchFormDatasResponseBody searchFormDatasResponseBody = YidaUtil.quickQueryTableSingle(appToken, systemToken, formId, startModifyTime);
        Long totalCount = searchFormDatasResponseBody.getTotalCount();
        int pageSize = 100;
        int l = (int) (totalCount / pageSize);
        if (totalCount % pageSize > 0) {
            l++;
        }

        for (int i = 1; i <= l; i++) {
            searchFormDatasRequest.setCurrentPage(i);
            searchFormDatasRequest.setPageSize(pageSize);
            SearchFormDatasResponseBody searchFormDatasResponseBody2 = YidaUtil.queryTableData(searchFormDatasRequest);

            List<T> dingTalkAllData = YidaUtil.transformDataToSimpleEntity(searchFormDatasResponseBody2, classes);
            consumer.accept(dingTalkAllData);
        }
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
