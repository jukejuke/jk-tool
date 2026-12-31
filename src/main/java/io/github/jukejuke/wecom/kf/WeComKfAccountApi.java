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
import java.util.List;
import java.util.Map;

/**
 * 企业微信-微信客服“获取客服账号列表”接口封装
 * 文档：https://developer.work.weixin.qq.com/document/path/94661
 *
 * @author yaosh
 * @date 2026-12-31
 */
@Slf4j
public class WeComKfAccountApi {

    private static final String DEFAULT_BASE_URL = "https://qyapi.weixin.qq.com";
    private static final String ACCOUNT_LIST_PATH = "/cgi-bin/kf/account/list";
    private static final int DEFAULT_OFFSET = 0;
    private static final int DEFAULT_LIMIT = 100;
    private static final int MAX_LIMIT = 100;
    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final String baseUrl;

    /**
     * 使用默认 OkHttpClient 和企业微信官方地址创建实例
     */
    public WeComKfAccountApi() {
        this(new OkHttpClient());
    }

    /**
     * 使用自定义 OkHttpClient 创建实例
     *
     * @param httpClient 自定义 OkHttpClient，为空时使用默认实例
     */
    public WeComKfAccountApi(OkHttpClient httpClient) {
        this(httpClient, DEFAULT_BASE_URL);
    }

    /**
     * 使用指定 OkHttpClient 和基础地址创建实例
     *
     * @param httpClient 自定义 OkHttpClient，为空时使用默认实例
     * @param baseUrl 接口基础地址，为空时使用企业微信官方地址
     */
    WeComKfAccountApi(OkHttpClient httpClient, String baseUrl) {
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
     * 获取客服账号列表（默认分页参数：offset=0，limit=100）
     *
     * @param accessToken 调用接口凭证
     * @return 客服账号列表响应
     * @throws IOException 网络请求或响应解析失败时抛出
     */
    public AccountListResponse listAccounts(String accessToken) throws IOException {
        return listAccounts(accessToken, DEFAULT_OFFSET, DEFAULT_LIMIT);
    }

    /**
     * 获取客服账号列表（分页）
     *
     * @param accessToken 调用接口凭证
     * @param offset 分页偏移量，从0开始
     * @param limit 分页大小，取值范围1~100
     * @return 客服账号列表响应
     * @throws IOException 网络请求或响应解析失败时抛出
     */
    public AccountListResponse listAccounts(String accessToken, int offset, int limit) throws IOException {
        if (accessToken == null || accessToken.trim().isEmpty()) {
            throw new IllegalArgumentException("访问令牌不能为空");
        }
        if (offset < 0) {
            throw new IllegalArgumentException("分页偏移量不能小于0");
        }
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new IllegalArgumentException("分页大小必须在1到100之间");
        }

        HttpUrl url = HttpUrl.get(baseUrl + ACCOUNT_LIST_PATH).newBuilder()
                .addQueryParameter("access_token", accessToken)
                .build();

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("offset", offset);
        requestBody.put("limit", limit);
        String requestJson = JSON.toJSONString(requestBody);

        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(requestJson, JSON_MEDIA_TYPE))
                .build();

        Response response;
        try {
            response = httpClient.newCall(request).execute();
        } catch (IOException e) {
            log.error("请求企业微信获取客服账号列表接口失败", e);
            throw new IOException("请求企业微信获取客服账号列表接口失败：" + e.getMessage(), e);
        }

        try (Response resp = response) {
            String responseBody = resp.body() == null ? "" : resp.body().string();
            if (!resp.isSuccessful()) {
                log.error("企业微信获取客服账号列表失败，HTTP状态码：{}，响应：{}", resp.code(), responseBody);
                throw new IOException("企业微信获取客服账号列表失败，HTTP状态码：" + resp.code());
            }
            if (responseBody.trim().isEmpty()) {
                throw new IOException("企业微信获取客服账号列表响应为空");
            }
            try {
                AccountListResponse result = JSON.parseObject(responseBody, AccountListResponse.class);
                if (result == null) {
                    throw new IOException("企业微信获取客服账号列表响应解析失败");
                }
                return result;
            } catch (JSONException e) {
                log.error("解析企业微信获取客服账号列表响应失败，响应：{}", responseBody, e);
                throw new IOException("解析企业微信获取客服账号列表响应失败：" + e.getMessage(), e);
            }
        }
    }

    /**
     * 获取客服账号列表响应
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class AccountListResponse {

        /**
         * 返回码
         */
        private Integer errcode;

        /**
         * 错误码描述
         */
        private String errmsg;

        /**
         * 账号信息列表
         */
        @JSONField(name = "account_list")
        private List<Account> accountList;
    }

    /**
     * 客服账号信息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class Account {

        /**
         * 客服账号ID
         */
        @JSONField(name = "open_kfid")
        private String openKfid;

        /**
         * 客服名称
         */
        private String name;

        /**
         * 客服头像URL
         */
        private String avatar;

        /**
         * 当前调用接口的应用身份是否有该客服账号的管理权限
         */
        @JSONField(name = "manage_privilege")
        private Boolean managePrivilege;
    }
}
