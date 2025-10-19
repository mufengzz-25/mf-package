package org.example.test;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasRequest;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasResponseBody;
import io.github.mufengzz.yida.util.DingdingUtilInFixture;
import io.github.mufengzz.yida.util.YidaUtil;
import lombok.extern.slf4j.Slf4j;
import org.example.ExampleApplication;
import org.example.entity.AllComponentDto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest(classes = ExampleApplication.class)
@Slf4j
public class Test1 {

@Test

    public void test2(){
    List<String> strings = new ArrayList<>();
    getclassInfo(strings.getClass());

}

    private void getclassInfo(Class clazz){
        System.out.println(clazz.getName());

    }


    @Test
    public void test1(){
//        SearchFormDatasRequest searchFormDatasRequest = dingStandardRequest("APP_J6VJ5TUE60FJ68H7B3BE", "IT5662C13MEE5E5TFT604B3OHOUU3EDKZDVML5D", "FORM-1C57A4CDB7CE4C0CA1222D2918CF8E88L69U");
//        SearchFormDatasResponseBody searchFormDatasResponseBody = YidaUtil.queryTableData(searchFormDatasRequest);
        String s = FileUtil.readString("classPath:./test/test.json", "UTF-8");
        SearchFormDatasResponseBody searchFormDatasResponseBody = JSONUtil.toBean(s, SearchFormDatasResponseBody.class);
        List<AllComponentDto> dingTalkAllData = DingdingUtilInFixture.getDingTalkAllData(searchFormDatasResponseBody, AllComponentDto.class);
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
