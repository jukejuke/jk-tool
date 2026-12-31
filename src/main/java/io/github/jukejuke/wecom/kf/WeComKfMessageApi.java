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
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 企业微信-微信客服“接收消息和事件”接口封装
 * 文档：https://developer.work.weixin.qq.com/document/path/94670
 *
 * @author yaosh
 * @date 2026-12-31
 */
@Slf4j
public class WeComKfMessageApi {

    private static final String DEFAULT_BASE_URL = "https://qyapi.weixin.qq.com";
    private static final String SYNC_MSG_PATH = "/cgi-bin/kf/sync_msg";
    private static final int DEFAULT_LIMIT = 1000;
    private static final int MAX_LIMIT = 1000;
    private static final int VOICE_FORMAT_AMR = 0;
    private static final int VOICE_FORMAT_SILK = 1;
    private static final int MAX_CURSOR_BYTES = 64;
    private static final int MAX_TOKEN_BYTES = 128;
    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final String baseUrl;

    /**
     * 使用默认 OkHttpClient 和企业微信官方地址创建实例
     */
    public WeComKfMessageApi() {
        this(new OkHttpClient());
    }

    /**
     * 使用自定义 OkHttpClient 创建实例
     *
     * @param httpClient 自定义 OkHttpClient，为空时使用默认实例
     */
    public WeComKfMessageApi(OkHttpClient httpClient) {
        this(httpClient, DEFAULT_BASE_URL);
    }

    /**
     * 使用指定 OkHttpClient 和基础地址创建实例
     *
     * @param httpClient 自定义 OkHttpClient，为空时使用默认实例
     * @param baseUrl 接口基础地址，为空时使用企业微信官方地址
     */
    WeComKfMessageApi(OkHttpClient httpClient, String baseUrl) {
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
     * 读取客服消息和事件（默认拉取数量1000、语音格式0-Amr，不带游标和令牌）
     *
     * @param accessToken 调用接口凭证
     * @param openKfid 客服账号ID
     * @return 读取消息响应
     * @throws IOException 网络请求或响应解析失败时抛出
     */
    public SyncMsgResponse syncMessages(String accessToken, String openKfid) throws IOException {
        return syncMessages(accessToken, openKfid, null, null, DEFAULT_LIMIT, VOICE_FORMAT_AMR);
    }

    /**
     * 读取客服消息和事件（完整参数）
     *
     * @param accessToken 调用接口凭证
     * @param openKfid 客服账号ID
     * @param cursor 上一次返回的 next_cursor，可为空
     * @param token 回调事件返回的 token，可为空
     * @param limit 期望请求的数据量，取值范围1~1000
     * @param voiceFormat 语音消息格式：0-Amr，1-Silk
     * @return 读取消息响应
     * @throws IOException 网络请求或响应解析失败时抛出
     */
    public SyncMsgResponse syncMessages(String accessToken, String openKfid, String cursor, String token,
                                        int limit, int voiceFormat) throws IOException {
        if (accessToken == null || accessToken.trim().isEmpty()) {
            throw new IllegalArgumentException("访问令牌不能为空");
        }
        if (openKfid == null || openKfid.trim().isEmpty()) {
            throw new IllegalArgumentException("客服账号ID不能为空");
        }
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new IllegalArgumentException("拉取数量必须在1到1000之间");
        }
        if (voiceFormat != VOICE_FORMAT_AMR && voiceFormat != VOICE_FORMAT_SILK) {
            throw new IllegalArgumentException("语音消息格式只能为0或1");
        }
        if (cursor != null && !cursor.trim().isEmpty()
                && cursor.getBytes(StandardCharsets.UTF_8).length > MAX_CURSOR_BYTES) {
            throw new IllegalArgumentException("游标长度不能超过64字节");
        }
        if (token != null && !token.trim().isEmpty()
                && token.getBytes(StandardCharsets.UTF_8).length > MAX_TOKEN_BYTES) {
            throw new IllegalArgumentException("令牌长度不能超过128字节");
        }

        HttpUrl url = HttpUrl.get(baseUrl + SYNC_MSG_PATH).newBuilder()
                .addQueryParameter("access_token", accessToken)
                .build();

        Map<String, Object> requestBody = new LinkedHashMap<>();
        if (cursor != null && !cursor.trim().isEmpty()) {
            requestBody.put("cursor", cursor);
        }
        if (token != null && !token.trim().isEmpty()) {
            requestBody.put("token", token);
        }
        requestBody.put("limit", limit);
        requestBody.put("voice_format", voiceFormat);
        requestBody.put("open_kfid", openKfid);
        String requestJson = JSON.toJSONString(requestBody);

        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(requestJson, JSON_MEDIA_TYPE))
                .build();

        Response response;
        try {
            response = httpClient.newCall(request).execute();
        } catch (IOException e) {
            log.error("请求企业微信读取客服消息接口失败", e);
            throw new IOException("请求企业微信读取客服消息接口失败：" + e.getMessage(), e);
        }

        try (Response resp = response) {
            String responseBody = resp.body() == null ? "" : resp.body().string();
            if (!resp.isSuccessful()) {
                log.error("企业微信读取客服消息失败，HTTP状态码：{}，响应：{}", resp.code(), responseBody);
                throw new IOException("企业微信读取客服消息失败，HTTP状态码：" + resp.code());
            }
            if (responseBody.trim().isEmpty()) {
                throw new IOException("企业微信读取客服消息响应为空");
            }
            try {
                SyncMsgResponse result = JSON.parseObject(responseBody, SyncMsgResponse.class);
                if (result == null) {
                    throw new IOException("解析企业微信读取客服消息响应失败");
                }
                return result;
            } catch (JSONException e) {
                log.error("解析企业微信读取客服消息响应失败，响应：{}", responseBody, e);
                throw new IOException("解析企业微信读取客服消息响应失败：" + e.getMessage(), e);
            }
        }
    }

    /**
     * 读取客服消息和事件响应
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SyncMsgResponse {

        /**
         * 返回码
         */
        private Integer errcode;

        /**
         * 错误码描述
         */
        private String errmsg;

        /**
         * 下次调用时携带的游标
         */
        @JSONField(name = "next_cursor")
        private String nextCursor;

        /**
         * 是否还有更多数据：0-否，1-是
         */
        @JSONField(name = "has_more")
        private Integer hasMore;

        /**
         * 消息列表
         */
        @JSONField(name = "msg_list")
        private List<Message> msgList;
    }

    /**
     * 客服消息或事件
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class Message {

        /**
         * 消息ID
         */
        private String msgid;

        /**
         * 客服账号ID
         */
        @JSONField(name = "open_kfid")
        private String openKfid;

        /**
         * 客户UserID
         */
        @JSONField(name = "external_userid")
        private String externalUserid;

        /**
         * 消息发送时间
         */
        @JSONField(name = "send_time")
        private Long sendTime;

        /**
         * 消息来源：3-微信客户发送，4-系统推送事件，5-接待人员发送
         */
        private Integer origin;

        /**
         * 从企业微信给客户发消息的接待人员userid
         */
        @JSONField(name = "servicer_userid")
        private String servicerUserid;

        /**
         * 消息类型
         */
        @JSONField(name = "msgtype")
        private String msgType;

        /**
         * 文本消息
         */
        private TextMessage text;

        /**
         * 图片消息
         */
        private ImageMessage image;

        /**
         * 语音消息
         */
        private VoiceMessage voice;

        /**
         * 视频消息
         */
        private VideoMessage video;

        /**
         * 文件消息
         */
        private FileMessage file;

        /**
         * 位置消息
         */
        private LocationMessage location;

        /**
         * 链接消息
         */
        private LinkMessage link;

        /**
         * 名片消息
         */
        @JSONField(name = "business_card")
        private BusinessCardMessage businessCard;

        /**
         * 小程序消息
         */
        private MiniprogramMessage miniprogram;

        /**
         * 菜单消息
         */
        private MsgMenuMessage msgmenu;

        /**
         * 视频号商品消息
         */
        @JSONField(name = "channels_shop_product")
        private ChannelsShopProductMessage channelsShopProduct;

        /**
         * 视频号订单消息
         */
        @JSONField(name = "channels_shop_order")
        private ChannelsShopOrderMessage channelsShopOrder;

        /**
         * 聊天记录消息
         */
        @JSONField(name = "merged_msg")
        private MergedMsgMessage mergedMsg;

        /**
         * 视频号消息
         */
        private ChannelsMessage channels;

        /**
         * 事件消息
         */
        private EventMessage event;
    }

    /**
     * 文本消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class TextMessage {

        /**
         * 文本内容
         */
        private String content;

        /**
         * 菜单消息触发的菜单ID
         */
        @JSONField(name = "menu_id")
        private String menuId;
    }

    /**
     * 图片消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class ImageMessage {

        /**
         * 图片文件ID
         */
        @JSONField(name = "media_id")
        private String mediaId;
    }

    /**
     * 语音消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class VoiceMessage {

        /**
         * 语音文件ID
         */
        @JSONField(name = "media_id")
        private String mediaId;
    }

    /**
     * 视频消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class VideoMessage {

        /**
         * 视频文件ID
         */
        @JSONField(name = "media_id")
        private String mediaId;
    }

    /**
     * 文件消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class FileMessage {

        /**
         * 文件ID
         */
        @JSONField(name = "media_id")
        private String mediaId;
    }

    /**
     * 位置消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class LocationMessage {

        /**
         * 纬度
         */
        private Double latitude;

        /**
         * 经度
         */
        private Double longitude;

        /**
         * 位置名
         */
        private String name;

        /**
         * 地址详情说明
         */
        private String address;
    }

    /**
     * 链接消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class LinkMessage {

        /**
         * 标题
         */
        private String title;

        /**
         * 描述
         */
        private String desc;

        /**
         * 点击后跳转的链接
         */
        private String url;

        /**
         * 缩略图链接
         */
        @JSONField(name = "pic_url")
        private String picUrl;
    }

    /**
     * 名片消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class BusinessCardMessage {

        /**
         * 名片userid
         */
        private String userid;
    }

    /**
     * 小程序消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class MiniprogramMessage {

        /**
         * 标题
         */
        private String title;

        /**
         * 小程序appid
         */
        private String appid;

        /**
         * 点击消息卡片后进入的小程序页面路径
         */
        private String pagepath;

        /**
         * 小程序消息封面的mediaid
         */
        @JSONField(name = "thumb_media_id")
        private String thumbMediaId;
    }

    /**
     * 菜单消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class MsgMenuMessage {

        /**
         * 起始文本
         */
        @JSONField(name = "head_content")
        private String headContent;

        /**
         * 菜单项配置
         */
        private List<MsgMenuItem> list;

        /**
         * 结束文本
         */
        @JSONField(name = "tail_content")
        private String tailContent;
    }

    /**
     * 菜单消息项
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class MsgMenuItem {

        /**
         * 菜单类型：click-回复菜单，view-超链接菜单，miniprogram-小程序菜单
         */
        private String type;

        /**
         * 回复菜单项
         */
        private MsgMenuClick click;

        /**
         * 超链接菜单项
         */
        private MsgMenuView view;

        /**
         * 小程序菜单项
         */
        private MsgMenuMiniprogram miniprogram;
    }

    /**
     * 回复菜单项内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class MsgMenuClick {

        /**
         * 菜单ID
         */
        private String id;

        /**
         * 菜单显示内容
         */
        private String content;
    }

    /**
     * 超链接菜单项内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class MsgMenuView {

        /**
         * 点击后跳转的链接
         */
        private String url;

        /**
         * 菜单显示内容
         */
        private String content;
    }

    /**
     * 小程序菜单项内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class MsgMenuMiniprogram {

        /**
         * 小程序appid
         */
        private String appid;

        /**
         * 点击后进入的小程序页面
         */
        private String pagepath;

        /**
         * 菜单显示内容
         */
        private String content;
    }

    /**
     * 视频号商品消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class ChannelsShopProductMessage {

        /**
         * 商品ID
         */
        @JSONField(name = "product_id")
        private String productId;

        /**
         * 商品图片
         */
        @JSONField(name = "head_image")
        private String headImage;

        /**
         * 商品标题
         */
        private String title;

        /**
         * 商品价格，以分为单位
         */
        @JSONField(name = "sales_price")
        private String salesPrice;

        /**
         * 店铺名称
         */
        @JSONField(name = "shop_nickname")
        private String shopNickname;

        /**
         * 店铺头像
         */
        @JSONField(name = "shop_head_image")
        private String shopHeadImage;
    }

    /**
     * 视频号订单消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class ChannelsShopOrderMessage {

        /**
         * 订单号
         */
        @JSONField(name = "order_id")
        private String orderId;

        /**
         * 商品标题
         */
        @JSONField(name = "product_titles")
        private String productTitles;

        /**
         * 订单价格描述
         */
        @JSONField(name = "price_wording")
        private String priceWording;

        /**
         * 订单状态
         */
        private String state;

        /**
         * 订单缩略图
         */
        @JSONField(name = "image_url")
        private String imageUrl;

        /**
         * 店铺名称
         */
        @JSONField(name = "shop_nickname")
        private String shopNickname;
    }

    /**
     * 聊天记录消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class MergedMsgMessage {

        /**
         * 聊天记录标题
         */
        private String title;

        /**
         * 消息记录内的消息内容
         */
        private List<MergedMsgItem> item;
    }

    /**
     * 聊天记录消息项
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class MergedMsgItem {

        /**
         * 发送时间
         */
        @JSONField(name = "send_time")
        private Long sendTime;

        /**
         * 消息类型
         */
        @JSONField(name = "msgtype")
        private String msgType;

        /**
         * 发送者名称
         */
        @JSONField(name = "sender_name")
        private String senderName;

        /**
         * 消息内容，JSON字符串
         */
        @JSONField(name = "msg_content")
        private String msgContent;
    }

    /**
     * 视频号消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class ChannelsMessage {

        /**
         * 视频号消息类型：1-视频号动态，2-视频号直播，3-视频号名片
         */
        @JSONField(name = "sub_type")
        private Integer subType;

        /**
         * 视频号名称
         */
        private String nickname;

        /**
         * 视频号动态标题
         */
        private String title;
    }

    /**
     * 事件消息内容
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class EventMessage {

        /**
         * 事件类型
         */
        @JSONField(name = "event_type")
        private String eventType;

        /**
         * 客服账号ID
         */
        @JSONField(name = "open_kfid")
        private String openKfid;

        /**
         * 客户UserID
         */
        @JSONField(name = "external_userid")
        private String externalUserid;

        /**
         * 进入会话的场景值
         */
        private String scene;

        /**
         * 进入会话的自定义参数
         */
        @JSONField(name = "scene_param")
        private String sceneParam;

        /**
         * 欢迎语code
         */
        @JSONField(name = "welcome_code")
        private String welcomeCode;

        /**
         * 进入会话的视频号信息
         */
        @JSONField(name = "wechat_channels")
        private WechatChannels wechatChannels;

        /**
         * 发送失败的消息msgid
         */
        @JSONField(name = "fail_msgid")
        private String failMsgid;

        /**
         * 消息发送失败类型
         */
        @JSONField(name = "fail_type")
        private Integer failType;

        /**
         * 接待人员userid
         */
        @JSONField(name = "servicer_userid")
        private String servicerUserid;

        /**
         * 接待状态：1-接待中，2-停止接待
         */
        private Integer status;

        /**
         * 停止接待子类型：0-停止接待，1-暂时挂起
         */
        @JSONField(name = "stop_type")
        private Integer stopType;

        /**
         * 会话变更类型
         */
        @JSONField(name = "change_type")
        private Integer changeType;

        /**
         * 老的接待人员userid
         */
        @JSONField(name = "old_servicer_userid")
        private String oldServicerUserid;

        /**
         * 新的接待人员userid
         */
        @JSONField(name = "new_servicer_userid")
        private String newServicerUserid;

        /**
         * 发送事件响应消息的code
         */
        @JSONField(name = "msg_code")
        private String msgCode;

        /**
         * 撤回的消息msgid
         */
        @JSONField(name = "recall_msgid")
        private String recallMsgid;

        /**
         * 拒收客户消息开关：1-拒收，0-取消拒收
         */
        @JSONField(name = "reject_switch")
        private Integer rejectSwitch;
    }

    /**
     * 进入会话的视频号信息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class WechatChannels {

        /**
         * 视频号名称
         */
        private String nickname;

        /**
         * 视频号小店名称
         */
        @JSONField(name = "shop_nickname")
        private String shopNickname;

        /**
         * 视频号场景值
         */
        private Integer scene;
    }
}
