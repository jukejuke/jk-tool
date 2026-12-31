package io.github.jukejuke.wecom.kf;

import okhttp3.OkHttpClient;

import java.io.IOException;

/**
 * 企业微信发送客服消息使用示例
 *
 * @author yaosh
 * @date 2026-12-31
 */
public class WeComKfSendMessageExample {

    /**
     * 演示发送文本客服消息并打印结果
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        // 替换为真实的企业微信接口凭证、客服账号ID和客户UserID
        String accessToken = "DplTwU_y46jlpIb6FGNxd-s_RwjUBgI41xvayiTbvwNoIzYYBysSSPeTH_notHlJlp_8mbi13gE2vSuZCdwHyTyUo2oGIcerrMkm8-ju1-VMcvSoCg4FuFqBJQhJe4USPzxd4xGH6VFLosQJrUE3Ase03nZ9T7Zvswq9TtVjm3OWq38HdN3ootztJyAG-lrN9ZW54KX0ay826k0MGO1KCg";
        String openKfid = "wk8C8aEAAApLLyFX3u9h38_-cYOup87Q";
        String touser = "wm8C8aEAAAr0m7QQZtaHNeBCd0eEYvYQ";

        // 创建接口实例，可传入自定义 OkHttpClient
        WeComKfMessageApi api = new WeComKfMessageApi(new OkHttpClient());

        WeComKfMessageApi.SendText text = new WeComKfMessageApi.SendText();
        text.setContent("你好，欢迎咨询");

        WeComKfMessageApi.SendMsgRequest request = new WeComKfMessageApi.SendMsgRequest();
        request.setTouser(touser);
        request.setOpenKfid(openKfid);
        // msgid 可选，不设置时由企业微信自动生成
        request.setMsgid("msg_" + System.currentTimeMillis());
        request.setMsgType("text");
        request.setText(text);

        try {
            WeComKfMessageApi.SendMsgResponse response = api.sendMessage(accessToken, request);
            System.out.println("errcode: " + response.getErrcode()
                    + "，errmsg: " + response.getErrmsg()
                    + "，msgid: " + response.getMsgid());
        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("请求异常: " + e.getMessage());
        }
    }
}
