package io.github.jukejuke.wecom.kf;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 企业微信-微信客服“获取会话状态”接口封装
 * 文档：https://developer.work.weixin.qq.com/document/path/94669
 *
 * @author yaosh
 * @date 2026-12-31
 */
@Slf4j
public class WeComKfServiceStateApi {

    private static final String DEFAULT_BASE_URL = "https://qyapi.weixin.qq.com";
    private static final String SERVICE_STATE_GET_PATH = "/cgi-bin/kf/service_state/get";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final String baseUrl;

    /**
     * 使用默认 OkHttpClient 和企业微信官方地址创建实例
     */
    public WeComKfServiceStateApi() {
        this(new OkHttpClient());
    }

    /**
     * 使用自定义 OkHttpClient 创建实例
     *
     * @param httpClient 自定义 OkHttpClient，为空时使用默认实例
     */
    public WeComKfServiceStateApi(OkHttpClient httpClient) {
        this(httpClient, DEFAULT_BASE_URL);
    }

    /**
     * 使用指定 OkHttpClient 和基础地址创建实例
     *
     * @param httpClient 自定义 OkHttpClient，为空时使用默认实例
     * @param baseUrl 接口基础地址，为空时使用企业微信官方地址
     */
    WeComKfServiceStateApi(OkHttpClient httpClient, String baseUrl) {
        this.httpClient = httpClient != null ? httpClient : new OkHttpClient();
        String resolvedBaseUrl = baseUrl == null ? DEFAULT_BASE_URL : baseUrl.trim();
        if (resolvedBaseUrl.isEmpty()) {
            resolvedBaseUrl = DEFAULT_BASE_URL;
        }
        while (resolvedBaseUrl.endsWith("/")) {
            resolvedBaseUrl = resolvedBaseUrl.substring(0, resolvedBaseUrl.length() - 1);
        }
        if (resolvedBaseUrl.isEmpty()) {
            resolvedBaseUrl = DEFAULT_BASE_URL;
        }
        this.baseUrl = resolvedBaseUrl;
    }

    /**
     * 获取会话状态
     *
     * @param accessToken 调用接口凭证
     * @param openKfid 客服账号ID
     * @param externalUserid 微信客户的external_userid
     * @return 获取会话状态响应
     * @throws IOException 网络请求或响应解析失败时抛出
     */
    public ServiceStateResponse getServiceState(String accessToken, String openKfid, String externalUserid)
            throws IOException {
        if (accessToken == null || accessToken.trim().isEmpty()) {
            throw new IllegalArgumentException("访问令牌不能为空");
        }
        if (openKfid == null || openKfid.trim().isEmpty()) {
            throw new IllegalArgumentException("客服账号ID不能为空");
        }
        if (externalUserid == null || externalUserid.trim().isEmpty()) {
            throw new IllegalArgumentException("微信客户的external_userid不能为空");
        }

        HttpUrl url = HttpUrl.get(baseUrl + SERVICE_STATE_GET_PATH).newBuilder()
                .addQueryParameter("access_token", accessToken)
                .build();

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("open_kfid", openKfid);
        requestBody.put("external_userid", externalUserid);
        String requestJson = JSON.toJSONString(requestBody);

        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(requestJson, JSON_MEDIA_TYPE))
                .build();

        Response response;
        try {
            response = httpClient.newCall(request).execute();
        } catch (IOException e) {
            log.error("请求企业微信获取会话状态接口失败", e);
            throw new IOException("请求企业微信获取会话状态接口失败：" + e.getMessage(), e);
        }

        try (Response resp = response) {
            String responseBody = resp.body() == null ? "" : resp.body().string();
            if (!resp.isSuccessful()) {
                log.error("企业微信获取会话状态失败，HTTP状态码：{}，响应：{}", resp.code(), responseBody);
                throw new IOException("企业微信获取会话状态失败，HTTP状态码：" + resp.code());
            }
            if (responseBody.trim().isEmpty()) {
                throw new IOException("企业微信获取会话状态响应为空");
            }
            try {
                ServiceStateResponse result = JSON.parseObject(responseBody, ServiceStateResponse.class);
                if (result == null) {
                    throw new IOException("解析企业微信获取会话状态响应失败");
                }
                return result;
            } catch (JSONException e) {
                log.error("解析企业微信获取会话状态响应失败，响应：{}", responseBody, e);
                throw new IOException("解析企业微信获取会话状态响应失败：" + e.getMessage(), e);
            }
        }
    }

    /**
     * 获取会话状态响应
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class ServiceStateResponse {

        /**
         * 返回码
         */
        private Integer errcode;

        /**
         * 错误码描述
         */
        private String errmsg;

        /**
         * 当前会话状态：0-未处理，1-由智能助手接待，2-待接入池排队中，3-由人工接待，4-已结束/未开始
         */
        @JSONField(name = "service_state")
        private Integer serviceState;

        /**
         * 接待人员userid，第三方应用为密文userid（open_userid），仅当service_state=3时有效
         */
        @JSONField(name = "servicer_userid")
        private String servicerUserid;
    }
}
