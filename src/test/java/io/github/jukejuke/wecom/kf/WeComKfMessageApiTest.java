package io.github.jukejuke.wecom.kf;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import okhttp3.OkHttpClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 企业微信读取客服消息和事件接口测试
 *
 * @author yaosh
 * @date 2026-12-31
 */
class WeComKfMessageApiTest {

    private MockWebServer mockWebServer;
    private WeComKfMessageApi api;

    /**
     * 启动 MockWebServer 并创建指向它的接口实例
     */
    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        api = new WeComKfMessageApi(new OkHttpClient(), mockWebServer.url("/").toString());
    }

    /**
     * 关闭 MockWebServer
     */
    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    /**
     * 验证完整参数请求及响应字段映射
     */
    @Test
    void testSyncMessagesSuccess() throws Exception {
        String responseJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"next_cursor\":\"next-cursor-1\","
                + "\"has_more\":1,\"msg_list\":[{"
                + "\"msgid\":\"msg-1\",\"open_kfid\":\"wk001\",\"external_userid\":\"wm001\","
                + "\"send_time\":1615478585,\"origin\":3,\"servicer_userid\":\"Zhangsan\","
                + "\"msgtype\":\"text\",\"text\":{\"content\":\"你好\",\"menu_id\":\"101\"}}]}";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json; charset=utf-8")
                .setBody(responseJson));

        WeComKfMessageApi.SyncMsgResponse response = api.syncMessages(
                "test-token", "wk001", "cursor-1", "callback-token", 20, 1);

        RecordedRequest request = mockWebServer.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(request);
        assertEquals("POST", request.getMethod());
        assertEquals("/cgi-bin/kf/sync_msg", request.getRequestUrl().encodedPath());
        assertEquals("test-token", request.getRequestUrl().queryParameter("access_token"));
        assertNotNull(request.getHeader("Content-Type"));
        assertTrue(request.getHeader("Content-Type").startsWith("application/json"));
        JSONObject requestBody = JSON.parseObject(request.getBody().readUtf8());
        assertEquals("cursor-1", requestBody.getString("cursor"));
        assertEquals("callback-token", requestBody.getString("token"));
        assertEquals(20, requestBody.getIntValue("limit"));
        assertEquals(1, requestBody.getIntValue("voice_format"));
        assertEquals("wk001", requestBody.getString("open_kfid"));

        assertEquals(Integer.valueOf(0), response.getErrcode());
        assertEquals("ok", response.getErrmsg());
        assertEquals("next-cursor-1", response.getNextCursor());
        assertEquals(Integer.valueOf(1), response.getHasMore());
        assertNotNull(response.getMsgList());
        assertEquals(1, response.getMsgList().size());

        WeComKfMessageApi.Message message = response.getMsgList().get(0);
        assertEquals("msg-1", message.getMsgid());
        assertEquals("wk001", message.getOpenKfid());
        assertEquals("wm001", message.getExternalUserid());
        assertEquals(Long.valueOf(1615478585L), message.getSendTime());
        assertEquals(Integer.valueOf(3), message.getOrigin());
        assertEquals("Zhangsan", message.getServicerUserid());
        assertEquals("text", message.getMsgType());
        assertNotNull(message.getText());
        assertEquals("你好", message.getText().getContent());
        assertEquals("101", message.getText().getMenuId());
    }

    /**
     * 验证默认重载发送 limit=1000、voice_format=0、open_kfid 且不带 cursor 和 token
     */
    @Test
    void testSyncMessagesWithDefaultOptions() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":0,\"msg_list\":[]}"));

        WeComKfMessageApi.SyncMsgResponse response = api.syncMessages("test-token", "wk001");

        RecordedRequest request = mockWebServer.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(request);
        JSONObject requestBody = JSON.parseObject(request.getBody().readUtf8());
        assertFalse(requestBody.containsKey("cursor"));
        assertFalse(requestBody.containsKey("token"));
        assertEquals(1000, requestBody.getIntValue("limit"));
        assertEquals(0, requestBody.getIntValue("voice_format"));
        assertEquals("wk001", requestBody.getString("open_kfid"));

        assertEquals(Integer.valueOf(0), response.getErrcode());
        assertEquals(Integer.valueOf(0), response.getHasMore());
        assertNotNull(response.getMsgList());
        assertTrue(response.getMsgList().isEmpty());
    }

    /**
     * 验证所有消息类型与事件类型载荷字段映射
     */
    @Test
    void testSyncMessagesParseAllMessageTypes() throws Exception {
        String msgList = ""
                + "{\"msgid\":\"m-text\",\"msgtype\":\"text\",\"text\":{\"content\":\"内容\",\"menu_id\":\"101\"}},"
                + "{\"msgid\":\"m-image\",\"msgtype\":\"image\",\"image\":{\"media_id\":\"img-1\"}},"
                + "{\"msgid\":\"m-voice\",\"msgtype\":\"voice\",\"voice\":{\"media_id\":\"voice-1\"}},"
                + "{\"msgid\":\"m-video\",\"msgtype\":\"video\",\"video\":{\"media_id\":\"video-1\"}},"
                + "{\"msgid\":\"m-file\",\"msgtype\":\"file\",\"file\":{\"media_id\":\"file-1\"}},"
                + "{\"msgid\":\"m-location\",\"msgtype\":\"location\",\"location\":{"
                + "\"latitude\":23.106021881103501,\"longitude\":113.320503234863,"
                + "\"name\":\"广州国际媒体港\",\"address\":\"广州市海珠区滨江东路\"}},"
                + "{\"msgid\":\"m-link\",\"msgtype\":\"link\",\"link\":{"
                + "\"title\":\"标题\",\"desc\":\"描述\",\"url\":\"https://example.com\","
                + "\"pic_url\":\"https://example.com/pic.png\"}},"
                + "{\"msgid\":\"m-card\",\"msgtype\":\"business_card\",\"business_card\":{\"userid\":\"zhangsan\"}},"
                + "{\"msgid\":\"m-miniprogram\",\"msgtype\":\"miniprogram\",\"miniprogram\":{"
                + "\"title\":\"小程序\",\"appid\":\"wx123\",\"pagepath\":\"pages/index\","
                + "\"thumb_media_id\":\"thumb-1\"}},"
                + "{\"msgid\":\"m-msgmenu\",\"msgtype\":\"msgmenu\",\"msgmenu\":{"
                + "\"head_content\":\"头部\",\"list\":["
                + "{\"type\":\"click\",\"click\":{\"id\":\"101\",\"content\":\"满意\"}},"
                + "{\"type\":\"view\",\"view\":{\"url\":\"https://example.com\",\"content\":\"查看\"}},"
                + "{\"type\":\"miniprogram\",\"miniprogram\":{\"appid\":\"wx123\",\"pagepath\":\"pages/index\",\"content\":\"打开\"}}"
                + "],\"tail_content\":\"尾部\"}},"
                + "{\"msgid\":\"m-product\",\"msgtype\":\"channels_shop_product\",\"channels_shop_product\":{"
                + "\"product_id\":\"p1\",\"head_image\":\"https://img\",\"title\":\"商品\","
                + "\"sales_price\":\"100\",\"shop_nickname\":\"店铺\",\"shop_head_image\":\"https://head\"}},"
                + "{\"msgid\":\"m-order\",\"msgtype\":\"channels_shop_order\",\"channels_shop_order\":{"
                + "\"order_id\":\"o1\",\"product_titles\":\"商品\",\"price_wording\":\"¥1\","
                + "\"state\":\"待发货\",\"image_url\":\"https://img\",\"shop_nickname\":\"店铺\"}},"
                + "{\"msgid\":\"m-merged\",\"msgtype\":\"merged_msg\",\"merged_msg\":{"
                + "\"title\":\"聊天记录\",\"item\":[{\"send_time\":1665649618,\"msgtype\":\"text\","
                + "\"sender_name\":\"发送者\",\"msg_content\":\"{\\\"msgtype\\\":\\\"text\\\"}\"}]}},"
                + "{\"msgid\":\"m-channels\",\"msgtype\":\"channels\",\"channels\":{"
                + "\"sub_type\":1,\"nickname\":\"视频号\",\"title\":\"动态\"}},"
                + "{\"msgid\":\"m-event-enter\",\"msgtype\":\"event\",\"event\":{"
                + "\"event_type\":\"enter_session\",\"open_kfid\":\"wk001\",\"external_userid\":\"wm001\","
                + "\"scene\":\"123\",\"scene_param\":\"abc\",\"welcome_code\":\"code1\","
                + "\"wechat_channels\":{\"nickname\":\"视频号\",\"shop_nickname\":\"小店\",\"scene\":1}}},"
                + "{\"msgid\":\"m-event-fail\",\"msgtype\":\"event\",\"event\":{"
                + "\"event_type\":\"msg_send_fail\",\"open_kfid\":\"wk001\",\"external_userid\":\"wm001\","
                + "\"fail_msgid\":\"fail-1\",\"fail_type\":4}},"
                + "{\"msgid\":\"m-event-servicer\",\"msgtype\":\"event\",\"event\":{"
                + "\"event_type\":\"servicer_status_change\",\"servicer_userid\":\"Zhangsan\","
                + "\"status\":2,\"stop_type\":1,\"open_kfid\":\"wk001\"}},"
                + "{\"msgid\":\"m-event-session\",\"msgtype\":\"event\",\"event\":{"
                + "\"event_type\":\"session_status_change\",\"open_kfid\":\"wk001\",\"external_userid\":\"wm001\","
                + "\"change_type\":2,\"old_servicer_userid\":\"old-user\",\"new_servicer_userid\":\"new-user\","
                + "\"msg_code\":\"msg-code-1\"}},"
                + "{\"msgid\":\"m-event-recall-user\",\"msgtype\":\"event\",\"event\":{"
                + "\"event_type\":\"user_recall_msg\",\"open_kfid\":\"wk001\",\"external_userid\":\"wm001\","
                + "\"recall_msgid\":\"recall-1\"}},"
                + "{\"msgid\":\"m-event-recall-servicer\",\"msgtype\":\"event\",\"event\":{"
                + "\"event_type\":\"servicer_recall_msg\",\"open_kfid\":\"wk001\",\"external_userid\":\"wm001\","
                + "\"recall_msgid\":\"recall-2\",\"servicer_userid\":\"Zhangsan\"}},"
                + "{\"msgid\":\"m-event-reject\",\"msgtype\":\"event\",\"event\":{"
                + "\"event_type\":\"reject_customer_msg_switch_change\",\"servicer_userid\":\"Zhangsan\","
                + "\"open_kfid\":\"wk001\",\"external_userid\":\"wm001\",\"reject_switch\":1}}";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":0,\"msg_list\":[" + msgList + "]}"));

        WeComKfMessageApi.SyncMsgResponse response = api.syncMessages("test-token", "wk001");
        List<WeComKfMessageApi.Message> messages = response.getMsgList();
        assertNotNull(messages);
        assertEquals(21, messages.size());

        WeComKfMessageApi.Message text = messages.get(0);
        assertEquals("内容", text.getText().getContent());
        assertEquals("101", text.getText().getMenuId());

        assertEquals("img-1", messages.get(1).getImage().getMediaId());
        assertEquals("voice-1", messages.get(2).getVoice().getMediaId());
        assertEquals("video-1", messages.get(3).getVideo().getMediaId());
        assertEquals("file-1", messages.get(4).getFile().getMediaId());

        WeComKfMessageApi.LocationMessage location = messages.get(5).getLocation();
        assertEquals(23.106021881103501, location.getLatitude(), 1e-9);
        assertEquals(113.320503234863, location.getLongitude(), 1e-9);
        assertEquals("广州国际媒体港", location.getName());
        assertEquals("广州市海珠区滨江东路", location.getAddress());

        WeComKfMessageApi.LinkMessage link = messages.get(6).getLink();
        assertEquals("标题", link.getTitle());
        assertEquals("描述", link.getDesc());
        assertEquals("https://example.com", link.getUrl());
        assertEquals("https://example.com/pic.png", link.getPicUrl());

        assertEquals("zhangsan", messages.get(7).getBusinessCard().getUserid());

        WeComKfMessageApi.MiniprogramMessage miniprogram = messages.get(8).getMiniprogram();
        assertEquals("小程序", miniprogram.getTitle());
        assertEquals("wx123", miniprogram.getAppid());
        assertEquals("pages/index", miniprogram.getPagepath());
        assertEquals("thumb-1", miniprogram.getThumbMediaId());

        WeComKfMessageApi.MsgMenuMessage msgMenu = messages.get(9).getMsgmenu();
        assertEquals("头部", msgMenu.getHeadContent());
        assertEquals("尾部", msgMenu.getTailContent());
        assertEquals(3, msgMenu.getList().size());
        assertEquals("click", msgMenu.getList().get(0).getType());
        assertEquals("101", msgMenu.getList().get(0).getClick().getId());
        assertEquals("满意", msgMenu.getList().get(0).getClick().getContent());
        assertEquals("https://example.com", msgMenu.getList().get(1).getView().getUrl());
        assertEquals("查看", msgMenu.getList().get(1).getView().getContent());
        assertEquals("wx123", msgMenu.getList().get(2).getMiniprogram().getAppid());
        assertEquals("pages/index", msgMenu.getList().get(2).getMiniprogram().getPagepath());
        assertEquals("打开", msgMenu.getList().get(2).getMiniprogram().getContent());

        WeComKfMessageApi.ChannelsShopProductMessage product = messages.get(10).getChannelsShopProduct();
        assertEquals("p1", product.getProductId());
        assertEquals("https://img", product.getHeadImage());
        assertEquals("商品", product.getTitle());
        assertEquals("100", product.getSalesPrice());
        assertEquals("店铺", product.getShopNickname());
        assertEquals("https://head", product.getShopHeadImage());

        WeComKfMessageApi.ChannelsShopOrderMessage order = messages.get(11).getChannelsShopOrder();
        assertEquals("o1", order.getOrderId());
        assertEquals("商品", order.getProductTitles());
        assertEquals("¥1", order.getPriceWording());
        assertEquals("待发货", order.getState());
        assertEquals("https://img", order.getImageUrl());
        assertEquals("店铺", order.getShopNickname());

        WeComKfMessageApi.MergedMsgMessage mergedMsg = messages.get(12).getMergedMsg();
        assertEquals("聊天记录", mergedMsg.getTitle());
        assertEquals(1, mergedMsg.getItem().size());
        WeComKfMessageApi.MergedMsgItem mergedItem = mergedMsg.getItem().get(0);
        assertEquals(Long.valueOf(1665649618L), mergedItem.getSendTime());
        assertEquals("text", mergedItem.getMsgType());
        assertEquals("发送者", mergedItem.getSenderName());
        assertEquals("{\"msgtype\":\"text\"}", mergedItem.getMsgContent());

        WeComKfMessageApi.ChannelsMessage channels = messages.get(13).getChannels();
        assertEquals(Integer.valueOf(1), channels.getSubType());
        assertEquals("视频号", channels.getNickname());
        assertEquals("动态", channels.getTitle());

        WeComKfMessageApi.EventMessage enterEvent = messages.get(14).getEvent();
        assertEquals("enter_session", enterEvent.getEventType());
        assertEquals("wk001", enterEvent.getOpenKfid());
        assertEquals("wm001", enterEvent.getExternalUserid());
        assertEquals("123", enterEvent.getScene());
        assertEquals("abc", enterEvent.getSceneParam());
        assertEquals("code1", enterEvent.getWelcomeCode());
        assertEquals("视频号", enterEvent.getWechatChannels().getNickname());
        assertEquals("小店", enterEvent.getWechatChannels().getShopNickname());
        assertEquals(Integer.valueOf(1), enterEvent.getWechatChannels().getScene());

        WeComKfMessageApi.EventMessage failEvent = messages.get(15).getEvent();
        assertEquals("msg_send_fail", failEvent.getEventType());
        assertEquals("fail-1", failEvent.getFailMsgid());
        assertEquals(Integer.valueOf(4), failEvent.getFailType());

        WeComKfMessageApi.EventMessage servicerEvent = messages.get(16).getEvent();
        assertEquals("servicer_status_change", servicerEvent.getEventType());
        assertEquals("Zhangsan", servicerEvent.getServicerUserid());
        assertEquals(Integer.valueOf(2), servicerEvent.getStatus());
        assertEquals(Integer.valueOf(1), servicerEvent.getStopType());

        WeComKfMessageApi.EventMessage sessionEvent = messages.get(17).getEvent();
        assertEquals("session_status_change", sessionEvent.getEventType());
        assertEquals(Integer.valueOf(2), sessionEvent.getChangeType());
        assertEquals("old-user", sessionEvent.getOldServicerUserid());
        assertEquals("new-user", sessionEvent.getNewServicerUserid());
        assertEquals("msg-code-1", sessionEvent.getMsgCode());

        WeComKfMessageApi.EventMessage recallUserEvent = messages.get(18).getEvent();
        assertEquals("user_recall_msg", recallUserEvent.getEventType());
        assertEquals("recall-1", recallUserEvent.getRecallMsgid());

        WeComKfMessageApi.EventMessage recallServicerEvent = messages.get(19).getEvent();
        assertEquals("servicer_recall_msg", recallServicerEvent.getEventType());
        assertEquals("recall-2", recallServicerEvent.getRecallMsgid());
        assertEquals("Zhangsan", recallServicerEvent.getServicerUserid());

        WeComKfMessageApi.EventMessage rejectEvent = messages.get(20).getEvent();
        assertEquals("reject_customer_msg_switch_change", rejectEvent.getEventType());
        assertEquals(Integer.valueOf(1), rejectEvent.getRejectSwitch());
    }

    /**
     * 验证企业微信业务错误响应按原样返回
     */
    @Test
    void testSyncMessagesBusinessError() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"errcode\":40014,\"errmsg\":\"invalid access_token\"}"));

        WeComKfMessageApi.SyncMsgResponse response = api.syncMessages("bad-token", "wk001");

        assertEquals(Integer.valueOf(40014), response.getErrcode());
        assertEquals("invalid access_token", response.getErrmsg());
        assertNull(response.getMsgList());
    }

    /**
     * 验证非法参数被拒绝且不发出 HTTP 请求
     */
    @Test
    void testInvalidParameters() {
        IllegalArgumentException blankTokenException = assertThrows(IllegalArgumentException.class,
                () -> api.syncMessages("  ", "wk001"));
        assertEquals("访问令牌不能为空", blankTokenException.getMessage());

        IllegalArgumentException nullTokenException = assertThrows(IllegalArgumentException.class,
                () -> api.syncMessages(null, "wk001"));
        assertEquals("访问令牌不能为空", nullTokenException.getMessage());

        IllegalArgumentException blankKfidException = assertThrows(IllegalArgumentException.class,
                () -> api.syncMessages("test-token", " "));
        assertEquals("客服账号ID不能为空", blankKfidException.getMessage());

        IllegalArgumentException nullKfidException = assertThrows(IllegalArgumentException.class,
                () -> api.syncMessages("test-token", null));
        assertEquals("客服账号ID不能为空", nullKfidException.getMessage());

        IllegalArgumentException zeroLimitException = assertThrows(IllegalArgumentException.class,
                () -> api.syncMessages("test-token", "wk001", null, null, 0, 0));
        assertEquals("拉取数量必须在1到1000之间", zeroLimitException.getMessage());

        IllegalArgumentException maxLimitException = assertThrows(IllegalArgumentException.class,
                () -> api.syncMessages("test-token", "wk001", null, null, 1001, 0));
        assertEquals("拉取数量必须在1到1000之间", maxLimitException.getMessage());

        IllegalArgumentException voiceFormatException = assertThrows(IllegalArgumentException.class,
                () -> api.syncMessages("test-token", "wk001", null, null, 1000, 2));
        assertEquals("语音消息格式只能为0或1", voiceFormatException.getMessage());

        String longCursor = repeatChar('a', 65);
        IllegalArgumentException cursorException = assertThrows(IllegalArgumentException.class,
                () -> api.syncMessages("test-token", "wk001", longCursor, null, 1000, 0));
        assertEquals("游标长度不能超过64字节", cursorException.getMessage());

        String longToken = repeatChar('a', 129);
        IllegalArgumentException tokenException = assertThrows(IllegalArgumentException.class,
                () -> api.syncMessages("test-token", "wk001", null, longToken, 1000, 0));
        assertEquals("令牌长度不能超过128字节", tokenException.getMessage());

        assertEquals(0, mockWebServer.getRequestCount());
    }

    /**
     * 验证 HTTP 非 2xx 响应时抛出中文 IOException
     */
    @Test
    void testHttpError() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .setBody("Internal Server Error"));

        IOException exception = assertThrows(IOException.class,
                () -> api.syncMessages("test-token", "wk001"));

        assertTrue(exception.getMessage().contains("HTTP状态码：500"));
    }

    /**
     * 验证响应体为空时抛出中文 IOException
     */
    @Test
    void testEmptyResponseBody() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(""));

        IOException exception = assertThrows(IOException.class,
                () -> api.syncMessages("test-token", "wk001"));

        assertTrue(exception.getMessage().contains("响应为空"));
    }

    /**
     * 验证非 JSON 响应体时抛出中文 IOException
     */
    @Test
    void testInvalidJsonResponseBody() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("not-json"));

        IOException exception = assertThrows(IOException.class,
                () -> api.syncMessages("test-token", "wk001"));

        assertTrue(exception.getMessage().contains("解析企业微信读取客服消息响应失败"));
    }

    /**
     * 生成指定长度的重复字符字符串
     *
     * @param ch 重复字符
     * @param length 长度
     * @return 重复字符字符串
     */
    private static String repeatChar(char ch, int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(ch);
        }
        return builder.toString();
    }
}
