package io.github.mufengzz.doc.controller;

import lombok.Data;


import org.springdoc.core.SpringDocConfigProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/v3/api-docs")
public class DocController {
    @Resource
    SpringDocConfigProperties springDocConfigProperties;

//@SaIgnore
    @GetMapping("/swagger-config")
    public Root gettest(){

        Root root = new Root();
        root.setConfigUrl("/v3/api-docs/swagger-config");
        root.setOauth2RedirectUrl("http://localhost:9095/swagger-ui/oauth2-redirect.html");
        List<SpringDocConfigProperties.GroupConfig> groupConfigs = springDocConfigProperties.getGroupConfigs();
        ArrayList<Urls> urlsArrayList = new ArrayList<>();
        for (SpringDocConfigProperties.GroupConfig groupConfig : groupConfigs) {
            Urls urls = new Urls();
            urls.setUrl("/v3/api-docs/"+groupConfig.getGroup());
            urls.setName(groupConfig.getGroup());
            urlsArrayList.add(urls);
        }
        root.setUrls(urlsArrayList);
        root.setValidatorUrl("");
        return root;

    }

@Data
    public static class Root{
        private String configUrl;
        private String oauth2RedirectUrl;
        private List<Urls> urls;
        private String validatorUrl;
    }
    @Data
    public static class Urls{
        private String url;
        private String name;
    }

}
