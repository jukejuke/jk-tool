package io.github.jukejuke.wecom.kf;

import okhttp3.OkHttpClient;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 企业微信读取客服消息和事件使用示例
 *
 * @author yaosh
 * @date 2026-12-31
 */
public class WeComKfMessageApiExample {

    private static final DateTimeFormatter SEND_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 演示分页拉取客服消息和事件并打印关键信息
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        // 替换为真实的企业微信接口凭证和客服账号ID
        String accessToken = "M8UYhNpsFVr3844ieYjQRJFyjfiYG-fbSMymwqWbIUFVhMs1AnH4ufh4sVu9ibuzJzCU5LlYXNy23-Vj-RrklpmKhb1S590mNNDl7bG15fPWfqKbyggfje4y9xkZDUdp5DQhYxkMDdi7v3Gxk69hfTylzpJszM0bglUDXEbyewnPqEUKYYz2KEEzgZkWUn5C8VbAzNQ9F-DoSLL2M27v5w";
        String openKfid = "wk8C8aEAAApLLyFX3u9h38_-cYOup87Q";

        // 创建接口实例，可传入自定义 OkHttpClient
        WeComKfMessageApi api = new WeComKfMessageApi(new OkHttpClient());

        String cursor = null;
        String token = null;
        try {
            while (true) {
                // 第一次不传游标和令牌，后续使用上一次返回的 next_cursor 继续拉取
                WeComKfMessageApi.SyncMsgResponse response =
                        api.syncMessages(accessToken, openKfid, cursor, token, 1000, 0);
                if (response.getErrcode() == null || response.getErrcode() != 0) {
                    System.out.println("拉取失败，errcode: " + response.getErrcode()
                            + "，errmsg: " + response.getErrmsg());
                    break;
                }
                printMessages(response.getMsgList());
                if (response.getHasMore() == null || response.getHasMore() == 0) {
                    break;
                }
                cursor = response.getNextCursor();
                token = null;
            }
        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("请求异常: " + e.getMessage());
        }
    }

    /**
     * 打印消息列表关键信息
     *
     * @param messages 消息列表
     */
    private static void printMessages(List<WeComKfMessageApi.Message> messages) {
        if (messages == null || messages.isEmpty()) {
            System.out.println("消息列表为空");
            return;
        }
        for (WeComKfMessageApi.Message message : messages) {
            StringBuilder line = new StringBuilder();
            line.append("msgid: ").append(message.getMsgid())
                    .append("，类型: ").append(message.getMsgType())
                    .append("，发送时间: ").append(formatSendTime(message.getSendTime()))
                    .append("，消息来源: ").append(message.getOrigin())
                    .append("，客户UserID: ").append(message.getExternalUserid())
                    .append("，接待人员userid: ").append(message.getServicerUserid());
            if (message.getText() != null) {
                line.append("，文本内容: ").append(message.getText().getContent());
            }
            if (message.getEvent() != null) {
                line.append("，事件类型: ").append(message.getEvent().getEventType());
            }
            System.out.println(line);
        }
    }

    /**
     * 格式化发送时间，时间戳后括号显示格式化时间
     *
     * @param sendTime 秒级时间戳
     * @return 格式化结果，时间戳为空时返回 null
     */
    private static String formatSendTime(Long sendTime) {
        if (sendTime == null) {
            return "null";
        }
        String formatted = Instant.ofEpochSecond(sendTime)
                .atZone(ZoneId.systemDefault())
                .format(SEND_TIME_FORMATTER);
        return sendTime + "(" + formatted + ")";
    }
}
