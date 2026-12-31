package io.github.jukejuke.wecom.kf;

import okhttp3.OkHttpClient;

import java.io.IOException;

/**
 * 企业微信获取会话状态使用示例
 *
 * @author yaosh
 * @date 2026-12-31
 */
public class WeComKfServiceStateApiExample {

    /**
     * 演示获取指定客服账号与客户的会话状态
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        // 替换为真实的企业微信接口凭证、客服账号ID和客户external_userid
        String accessToken = "DplTwU_y46jlpIb6FGNxd-s_RwjUBgI41xvayiTbvwNoIzYYBysSSPeTH_notHlJlp_8mbi13gE2vSuZCdwHyTyUo2oGIcerrMkm8-ju1-VMcvSoCg4FuFqBJQhJe4USPzxd4xGH6VFLosQJrUE3Ase03nZ9T7Zvswq9TtVjm3OWq38HdN3ootztJyAG-lrN9ZW54KX0ay826k0MGO1KCg";
        String openKfid = "wk8C8aEAAApLLyFX3u9h38_-cYOup87Q";
        String externalUserid = "wm8C8aEAAAr0m7QQZtaHNeBCd0eEYvYQ";

        // 创建接口实例，可传入自定义 OkHttpClient
        WeComKfServiceStateApi api = new WeComKfServiceStateApi(new OkHttpClient());

        try {
            WeComKfServiceStateApi.ServiceStateResponse response =
                    api.getServiceState(accessToken, openKfid, externalUserid);
            if (response.getErrcode() == null || response.getErrcode() != 0) {
                System.out.println("获取失败，errcode: " + response.getErrcode()
                        + "，errmsg: " + response.getErrmsg());
                return;
            }
            System.out.println("获取成功");
            System.out.println("service_state: " + response.getServiceState()
                    + "(" + describeServiceState(response.getServiceState()) + ")");
            System.out.println("servicer_userid: " + response.getServicerUserid());
        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("请求异常: " + e.getMessage());
        }
    }

    /**
     * 将会话状态码转换为中文说明
     *
     * @param serviceState 会话状态码
     * @return 状态中文说明
     */
    private static String describeServiceState(Integer serviceState) {
        if (serviceState == null) {
            return "未知";
        }
        switch (serviceState) {
            case 0:
                return "未处理";
            case 1:
                return "由智能助手接待";
            case 2:
                return "待接入池排队中";
            case 3:
                return "由人工接待";
            case 4:
                return "已结束/未开始";
            default:
                return "未知";
        }
    }
}
