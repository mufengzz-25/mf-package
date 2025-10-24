package io.github.mufengzz.yida.service;

public interface DingClientService {
    com.aliyun.dingtalkoauth2_1_0.Client auth2Client();
    com.aliyun.dingtalkyida_2_0.Client yida2Client();
    com.aliyun.dingtalkyida_1_0.Client yidaClient();

}
