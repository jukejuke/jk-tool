package io.github.jukejuke.wecom.auth;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

/**
 * 企业微信-获取 access_token 接口封装
 * 文档：https://developer.work.weixin.qq.com/document/path/91039
 *
 * @author yaosh
 * @date 2026-12-31
 */
@Slf4j
public class WeComAccessTokenApi {

    private static final String DEFAULT_BASE_URL = "https://qyapi.weixin.qq.com";
    private static final String GET_TOKEN_PATH = "/cgi-bin/gettoken";

    private final OkHttpClient httpClient;
    private final String baseUrl;

    /**
     * 使用默认 OkHttpClient 和企业微信官方地址创建实例
     */
    public WeComAccessTokenApi() {
        this(new OkHttpClient());
    }

    /**
     * 使用自定义 OkHttpClient 创建实例
     *
     * @param httpClient 自定义 OkHttpClient，为空时使用默认实例
     */
    public WeComAccessTokenApi(OkHttpClient httpClient) {
        this(httpClient, DEFAULT_BASE_URL);
    }

    /**
     * 使用指定 OkHttpClient 和基础地址创建实例
     *
     * @param httpClient 自定义 OkHttpClient，为空时使用默认实例
     * @param baseUrl 接口基础地址，为空时使用企业微信官方地址
     */
    WeComAccessTokenApi(OkHttpClient httpClient, String baseUrl) {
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
     * 获取企业微信 access_token
     *
     * @param corpId 企业ID
     * @param corpSecret 应用的凭证密钥
     * @return access_token 获取响应
     * @throws IOException 网络请求或响应解析失败时抛出
     */
    public AccessTokenResponse getAccessToken(String corpId, String corpSecret) throws IOException {
        if (corpId == null || corpId.trim().isEmpty()) {
            throw new IllegalArgumentException("企业ID不能为空");
        }
        if (corpSecret == null || corpSecret.trim().isEmpty()) {
            throw new IllegalArgumentException("应用凭证密钥不能为空");
        }

        HttpUrl url = HttpUrl.get(baseUrl + GET_TOKEN_PATH).newBuilder()
                .addQueryParameter("corpid", corpId)
                .addQueryParameter("corpsecret", corpSecret)
                .build();
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        Response response;
        try {
            response = httpClient.newCall(request).execute();
        } catch (IOException e) {
            log.error("请求企业微信获取access_token接口失败", e);
            throw new IOException("请求企业微信获取access_token接口失败", e);
        }

        try (Response resp = response) {
            if (!resp.isSuccessful()) {
                log.error("企业微信获取access_token失败，HTTP状态码：{}", resp.code());
                throw new IOException("企业微信获取access_token失败，HTTP状态码：" + resp.code());
            }
            String responseBody = resp.body() == null ? "" : resp.body().string();
            if (responseBody.trim().isEmpty()) {
                throw new IOException("企业微信获取access_token响应为空");
            }
            try {
                AccessTokenResponse result = JSON.parseObject(responseBody, AccessTokenResponse.class);
                if (result == null) {
                    throw new IOException("解析企业微信获取access_token响应失败");
                }
                return result;
            } catch (JSONException e) {
                log.error("解析企业微信获取access_token响应失败", e);
                throw new IOException("解析企业微信获取access_token响应失败", e);
            }
        }
    }

    /**
     * 获取 access_token 响应
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class AccessTokenResponse {

        /**
         * 返回码
         */
        private Integer errcode;

        /**
         * 错误码描述
         */
        private String errmsg;

        /**
         * 获取到的凭证
         */
        @JSONField(name = "access_token")
        private String accessToken;

        /**
         * 凭证的有效时间（秒）
         */
        @JSONField(name = "expires_in")
        private Integer expiresIn;
    }
}
