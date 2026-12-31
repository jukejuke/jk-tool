package io.github.jukejuke.wecom.auth;

import okhttp3.OkHttpClient;

import java.io.IOException;

/**
 * 企业微信获取 access_token 使用示例
 *
 * @author yaosh
 * @date 2026-12-31
 */
public class WeComAccessTokenApiExample {

    /**
     * 演示获取企业微信 access_token
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        // 替换为真实的企业ID和应用凭证密钥
        String corpId = "your-corp-id";
        String corpSecret = "your-corp-secret";

        // 创建接口实例，可传入自定义 OkHttpClient
        WeComAccessTokenApi api = new WeComAccessTokenApi(new OkHttpClient());

        try {
            WeComAccessTokenApi.AccessTokenResponse response = api.getAccessToken(corpId, corpSecret);
            if (response.getErrcode() != null && response.getErrcode() == 0) {
                System.out.println("获取成功");
                System.out.println("access_token: " + response.getAccessToken());
                System.out.println("expires_in: " + response.getExpiresIn());
            } else {
                System.out.println("获取失败，errcode: " + response.getErrcode()
                        + "，errmsg: " + response.getErrmsg());
            }
        } catch (IOException e) {
            System.err.println("请求异常: " + e.getMessage());
        }
    }
}
