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
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 企业微信-微信客服消息接口封装（接收与发送）
 * 文档：https://developer.work.weixin.qq.com/document/path/94670
 * 文档：https://developer.work.weixin.qq.com/document/path/94677
 *
 * @author yaosh
 * @date 2026-12-31
 */
@Slf4j
public class WeComKfMessageApi {

    private static final String DEFAULT_BASE_URL = "https://qyapi.weixin.qq.com";
    private static final String SYNC_MSG_PATH = "/cgi-bin/kf/sync_msg";
    private static final String SEND_MSG_PATH = "/cgi-bin/kf/send_msg";
    private static final int DEFAULT_LIMIT = 1000;
    private static final int MAX_LIMIT = 1000;
    private static final int VOICE_FORMAT_AMR = 0;
    private static final int VOICE_FORMAT_SILK = 1;
    private static final int MAX_CURSOR_BYTES = 64;
    private static final int MAX_TOKEN_BYTES = 128;
    private static final int MAX_MSG_ID_BYTES = 32;
    private static final Pattern MSG_ID_PATTERN = Pattern.compile("[0-9a-zA-Z_-]+");
    private static final Set<String> SUPPORTED_MSG_TYPES = Set.of(
            "text", "image", "voice", "video", "file", "link",
            "miniprogram", "msgmenu", "location", "ca_link");
    private static final int MAX_TEXT_CONTENT_BYTES = 2048;
    private static final int MAX_LINK_TITLE_BYTES = 128;
    private static final int MAX_LINK_DESC_BYTES = 512;
    private static final int MAX_LINK_URL_BYTES = 2048;
    private static final int MAX_MINIPROGRAM_TITLE_BYTES = 64;
    private static final int MAX_MSG_MENU_TEXT_BYTES = 1024;
    private static final int MAX_MSG_MENU_LIST_SIZE = 50;
    private static final int MAX_MSG_MENU_ACTION_SIZE = 10;
    private static final int MAX_MSG_MENU_CLICK_ID_BYTES = 128;
    private static final int MAX_MSG_MENU_CLICK_CONTENT_BYTES = 128;
    private static final int MAX_MSG_MENU_VIEW_URL_BYTES = 2048;
    private static final int MAX_MSG_MENU_VIEW_CONTENT_BYTES = 1024;
    private static final int MAX_MSG_MENU_MINIPROGRAM_APPID_BYTES = 32;
    private static final int MAX_MSG_MENU_MINIPROGRAM_PAGEPATH_BYTES = 1024;
    private static final int MAX_MSG_MENU_MINIPROGRAM_CONTENT_BYTES = 1024;
    private static final int MAX_MSG_MENU_TEXT_CONTENT_BYTES = 256;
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
     * 发送客服消息
     *
     * @param accessToken 调用接口凭证
     * @param request 发送消息请求
     * @return 发送消息响应
     * @throws IOException 网络请求或响应解析失败时抛出
     */
    public SendMsgResponse sendMessage(String accessToken, SendMsgRequest request) throws IOException {
        if (accessToken == null || accessToken.trim().isEmpty()) {
            throw new IllegalArgumentException("访问令牌不能为空");
        }
        if (request == null) {
            throw new IllegalArgumentException("发送消息请求不能为空");
        }
        validateSendRequest(request);

        HttpUrl url = HttpUrl.get(baseUrl + SEND_MSG_PATH).newBuilder()
                .addQueryParameter("access_token", accessToken)
                .build();

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("touser", request.getTouser());
        requestBody.put("open_kfid", request.getOpenKfid());
        if (request.getMsgid() != null && !request.getMsgid().isEmpty()) {
            requestBody.put("msgid", request.getMsgid());
        }
        requestBody.put("msgtype", request.getMsgType());
        switch (request.getMsgType()) {
            case "text":
                requestBody.put("text", request.getText());
                break;
            case "image":
                requestBody.put("image", request.getImage());
                break;
            case "voice":
                requestBody.put("voice", request.getVoice());
                break;
            case "video":
                requestBody.put("video", request.getVideo());
                break;
            case "file":
                requestBody.put("file", request.getFile());
                break;
            case "link":
                requestBody.put("link", request.getLink());
                break;
            case "miniprogram":
                requestBody.put("miniprogram", request.getMiniprogram());
                break;
            case "msgmenu":
                requestBody.put("msgmenu", request.getMsgmenu());
                break;
            case "location":
                requestBody.put("location", request.getLocation());
                break;
            case "ca_link":
                requestBody.put("ca_link", request.getCaLink());
                break;
            default:
                throw new IllegalArgumentException("不支持的消息类型：" + request.getMsgType());
        }
        String requestJson = JSON.toJSONString(requestBody);

        Request httpRequest = new Request.Builder()
                .url(url)
                .post(RequestBody.create(requestJson, JSON_MEDIA_TYPE))
                .build();

        Response response;
        try {
            response = httpClient.newCall(httpRequest).execute();
        } catch (IOException e) {
            log.error("请求企业微信发送客服消息接口失败", e);
            throw new IOException("请求企业微信发送客服消息接口失败：" + e.getMessage(), e);
        }

        try (Response resp = response) {
            String responseBody = resp.body() == null ? "" : resp.body().string();
            if (!resp.isSuccessful()) {
                log.error("企业微信发送客服消息失败，HTTP状态码：{}，响应：{}", resp.code(), responseBody);
                throw new IOException("企业微信发送客服消息失败，HTTP状态码：" + resp.code());
            }
            if (responseBody.trim().isEmpty()) {
                throw new IOException("企业微信发送客服消息响应为空");
            }
            try {
                SendMsgResponse result = JSON.parseObject(responseBody, SendMsgResponse.class);
                if (result == null) {
                    throw new IOException("解析企业微信发送客服消息响应失败");
                }
                return result;
            } catch (JSONException e) {
                log.error("解析企业微信发送客服消息响应失败，响应：{}", responseBody, e);
                throw new IOException("解析企业微信发送客服消息响应失败：" + e.getMessage(), e);
            }
        }
    }

    /**
     * 校验发送消息请求
     *
     * @param request 发送消息请求
     */
    private static void validateSendRequest(SendMsgRequest request) {
        requireNonBlank(request.getTouser(), "客户UserID不能为空");
        requireNonBlank(request.getOpenKfid(), "客服账号ID不能为空");
        String msgid = request.getMsgid();
        if (msgid != null && !msgid.isEmpty()) {
            requireMaxBytes(msgid, MAX_MSG_ID_BYTES, "消息ID长度不能超过32字节");
            if (!MSG_ID_PATTERN.matcher(msgid).matches()) {
                throw new IllegalArgumentException("消息ID只能包含字母、数字、下划线和中划线");
            }
        }
        String msgType = request.getMsgType();
        requireNonBlank(msgType, "消息类型不能为空");
        if (!SUPPORTED_MSG_TYPES.contains(msgType)) {
            throw new IllegalArgumentException("不支持的消息类型：" + msgType);
        }
        switch (msgType) {
            case "text": {
                SendText text = request.getText();
                if (text == null) {
                    throw new IllegalArgumentException("文本消息不能为空");
                }
                requireNonBlank(text.getContent(), "文本消息内容不能为空");
                requireMaxBytes(text.getContent(), MAX_TEXT_CONTENT_BYTES, "文本消息内容不能超过2048字节");
                break;
            }
            case "image": {
                SendImage image = request.getImage();
                if (image == null) {
                    throw new IllegalArgumentException("图片消息不能为空");
                }
                requireNonBlank(image.getMediaId(), "图片文件ID不能为空");
                break;
            }
            case "voice": {
                SendVoice voice = request.getVoice();
                if (voice == null) {
                    throw new IllegalArgumentException("语音消息不能为空");
                }
                requireNonBlank(voice.getMediaId(), "语音文件ID不能为空");
                break;
            }
            case "video": {
                SendVideo video = request.getVideo();
                if (video == null) {
                    throw new IllegalArgumentException("视频消息不能为空");
                }
                requireNonBlank(video.getMediaId(), "视频文件ID不能为空");
                break;
            }
            case "file": {
                SendFile file = request.getFile();
                if (file == null) {
                    throw new IllegalArgumentException("文件消息不能为空");
                }
                requireNonBlank(file.getMediaId(), "文件ID不能为空");
                break;
            }
            case "link": {
                SendLink link = request.getLink();
                if (link == null) {
                    throw new IllegalArgumentException("图文链接消息不能为空");
                }
                requireNonBlank(link.getTitle(), "图文链接标题不能为空");
                requireMaxBytes(link.getTitle(), MAX_LINK_TITLE_BYTES, "图文链接标题不能超过128字节");
                requireMaxBytes(link.getDesc(), MAX_LINK_DESC_BYTES, "图文链接描述不能超过512字节");
                requireNonBlank(link.getUrl(), "图文链接地址不能为空");
                requireMaxBytes(link.getUrl(), MAX_LINK_URL_BYTES, "图文链接地址不能超过2048字节");
                if (!link.getUrl().regionMatches(true, 0, "http://", 0, 7)
                        && !link.getUrl().regionMatches(true, 0, "https://", 0, 8)) {
                    throw new IllegalArgumentException("图文链接地址必须以http://或https://开头");
                }
                requireNonBlank(link.getThumbMediaId(), "图文链接缩略图媒体ID不能为空");
                break;
            }
            case "miniprogram": {
                SendMiniprogram miniprogram = request.getMiniprogram();
                if (miniprogram == null) {
                    throw new IllegalArgumentException("小程序消息不能为空");
                }
                requireNonBlank(miniprogram.getAppid(), "小程序appid不能为空");
                requireMaxBytes(miniprogram.getTitle(), MAX_MINIPROGRAM_TITLE_BYTES,
                        "小程序消息标题不能超过64字节");
                requireNonBlank(miniprogram.getThumbMediaId(), "小程序消息封面媒体ID不能为空");
                requireNonBlank(miniprogram.getPagepath(), "小程序页面路径不能为空");
                break;
            }
            case "msgmenu": {
                SendMsgMenu msgMenu = request.getMsgmenu();
                if (msgMenu == null) {
                    throw new IllegalArgumentException("菜单消息不能为空");
                }
                requireMaxBytes(msgMenu.getHeadContent(), MAX_MSG_MENU_TEXT_BYTES,
                        "菜单消息起始文本不能超过1024字节");
                requireMaxBytes(msgMenu.getTailContent(), MAX_MSG_MENU_TEXT_BYTES,
                        "菜单消息结束文本不能超过1024字节");
                List<SendMsgMenuItem> menuItems = msgMenu.getList();
                if (menuItems != null) {
                    if (menuItems.size() > MAX_MSG_MENU_LIST_SIZE) {
                        throw new IllegalArgumentException("菜单消息列表不能超过50项");
                    }
                    int actionCount = 0;
                    for (SendMsgMenuItem menuItem : menuItems) {
                        if (menuItem != null && ("click".equals(menuItem.getType())
                                || "view".equals(menuItem.getType())
                                || "miniprogram".equals(menuItem.getType()))) {
                            actionCount++;
                        }
                    }
                    if (actionCount > MAX_MSG_MENU_ACTION_SIZE) {
                        throw new IllegalArgumentException(
                                "菜单消息中click、view、miniprogram类型的菜单项合计不能超过10个");
                    }
                    for (int i = 0; i < menuItems.size(); i++) {
                        validateMsgMenuItem(menuItems.get(i), i + 1);
                    }
                }
                break;
            }
            case "location": {
                SendLocation location = request.getLocation();
                if (location == null) {
                    throw new IllegalArgumentException("地理位置消息不能为空");
                }
                if (location.getLatitude() == null) {
                    throw new IllegalArgumentException("地理位置纬度不能为空");
                }
                double latitude = location.getLatitude();
                if (Double.isNaN(latitude) || latitude < -90 || latitude > 90) {
                    throw new IllegalArgumentException("地理位置纬度必须在-90到90之间");
                }
                if (location.getLongitude() == null) {
                    throw new IllegalArgumentException("地理位置经度不能为空");
                }
                double longitude = location.getLongitude();
                if (Double.isNaN(longitude) || longitude < -180 || longitude > 180) {
                    throw new IllegalArgumentException("地理位置经度必须在-180到180之间");
                }
                break;
            }
            case "ca_link": {
                SendCaLink caLink = request.getCaLink();
                if (caLink == null) {
                    throw new IllegalArgumentException("获客链接消息不能为空");
                }
                requireNonBlank(caLink.getLinkUrl(), "获客链接地址不能为空");
                break;
            }
            default:
                throw new IllegalArgumentException("不支持的消息类型：" + msgType);
        }
    }

    /**
     * 校验菜单消息项
     *
     * @param item 菜单项
     * @param index 菜单项序号（从1开始）
     */
    private static void validateMsgMenuItem(SendMsgMenuItem item, int index) {
        String prefix = "菜单消息第" + index + "项";
        if (item == null) {
            throw new IllegalArgumentException(prefix + "不能为空");
        }
        String type = item.getType();
        requireNonBlank(type, prefix + "类型不能为空");
        switch (type) {
            case "click": {
                SendMsgMenuClick click = item.getClick();
                if (click == null) {
                    throw new IllegalArgumentException(prefix + "click配置不能为空");
                }
                if (click.getId() != null) {
                    requireNonBlank(click.getId(), prefix + "click菜单ID不能为空");
                    requireMaxBytes(click.getId(), MAX_MSG_MENU_CLICK_ID_BYTES,
                            prefix + "click菜单ID不能超过128字节");
                }
                requireNonBlank(click.getContent(), prefix + "click菜单显示内容不能为空");
                requireMaxBytes(click.getContent(), MAX_MSG_MENU_CLICK_CONTENT_BYTES,
                        prefix + "click菜单显示内容不能超过128字节");
                break;
            }
            case "view": {
                SendMsgMenuView view = item.getView();
                if (view == null) {
                    throw new IllegalArgumentException(prefix + "view配置不能为空");
                }
                requireNonBlank(view.getUrl(), prefix + "view链接不能为空");
                requireMaxBytes(view.getUrl(), MAX_MSG_MENU_VIEW_URL_BYTES,
                        prefix + "view链接不能超过2048字节");
                requireNonBlank(view.getContent(), prefix + "view菜单显示内容不能为空");
                requireMaxBytes(view.getContent(), MAX_MSG_MENU_VIEW_CONTENT_BYTES,
                        prefix + "view菜单显示内容不能超过1024字节");
                break;
            }
            case "miniprogram": {
                SendMsgMenuMiniprogram miniprogram = item.getMiniprogram();
                if (miniprogram == null) {
                    throw new IllegalArgumentException(prefix + "miniprogram配置不能为空");
                }
                requireNonBlank(miniprogram.getAppid(), prefix + "miniprogram的appid不能为空");
                requireMaxBytes(miniprogram.getAppid(), MAX_MSG_MENU_MINIPROGRAM_APPID_BYTES,
                        prefix + "miniprogram的appid不能超过32字节");
                requireNonBlank(miniprogram.getPagepath(), prefix + "miniprogram的pagepath不能为空");
                requireMaxBytes(miniprogram.getPagepath(), MAX_MSG_MENU_MINIPROGRAM_PAGEPATH_BYTES,
                        prefix + "miniprogram的pagepath不能超过1024字节");
                requireNonBlank(miniprogram.getContent(), prefix + "miniprogram菜单显示内容不能为空");
                requireMaxBytes(miniprogram.getContent(), MAX_MSG_MENU_MINIPROGRAM_CONTENT_BYTES,
                        prefix + "miniprogram菜单显示内容不能超过1024字节");
                break;
            }
            case "text": {
                SendMsgMenuText text = item.getText();
                if (text == null) {
                    throw new IllegalArgumentException(prefix + "text配置不能为空");
                }
                requireNonBlank(text.getContent(), prefix + "text内容不能为空");
                requireMaxBytes(text.getContent(), MAX_MSG_MENU_TEXT_CONTENT_BYTES,
                        prefix + "text内容不能超过256字节");
                if (text.getNoNewline() != null
                        && text.getNoNewline() != 0 && text.getNoNewline() != 1) {
                    throw new IllegalArgumentException(prefix + "no_newline只能为0或1");
                }
                break;
            }
            default:
                throw new IllegalArgumentException(prefix + "类型不支持：" + type);
        }
    }

    /**
     * 校验字符串非空且非空白
     *
     * @param value 待校验字符串
     * @param message 校验失败提示
     */
    private static void requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 校验字符串 UTF-8 字节长度不超过上限
     *
     * @param value 待校验字符串
     * @param maxBytes 最大字节数
     * @param message 校验失败提示
     */
    private static void requireMaxBytes(String value, int maxBytes, String message) {
        if (value != null && value.getBytes(StandardCharsets.UTF_8).length > maxBytes) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 发送消息请求
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendMsgRequest {

        /**
         * 指定接收消息的客户UserID
         */
        private String touser;

        /**
         * 指定发送消息的客服账号ID
         */
        @JSONField(name = "open_kfid")
        private String openKfid;

        /**
         * 指定消息ID，可为空
         */
        private String msgid;

        /**
         * 消息类型
         */
        @JSONField(name = "msgtype")
        private String msgType;

        /**
         * 文本消息
         */
        private SendText text;

        /**
         * 图片消息
         */
        private SendImage image;

        /**
         * 语音消息
         */
        private SendVoice voice;

        /**
         * 视频消息
         */
        private SendVideo video;

        /**
         * 文件消息
         */
        private SendFile file;

        /**
         * 图文链接消息
         */
        private SendLink link;

        /**
         * 小程序消息
         */
        private SendMiniprogram miniprogram;

        /**
         * 菜单消息
         */
        private SendMsgMenu msgmenu;

        /**
         * 地理位置消息
         */
        private SendLocation location;

        /**
         * 获客链接消息
         */
        @JSONField(name = "ca_link")
        private SendCaLink caLink;
    }

    /**
     * 发送消息响应
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendMsgResponse {

        /**
         * 返回码
         */
        private Integer errcode;

        /**
         * 错误码描述
         */
        private String errmsg;

        /**
         * 消息ID
         */
        private String msgid;
    }

    /**
     * 发送文本消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendText {

        /**
         * 消息内容，最长不超过2048字节
         */
        private String content;
    }

    /**
     * 发送图片消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendImage {

        /**
         * 图片文件ID
         */
        @JSONField(name = "media_id")
        private String mediaId;
    }

    /**
     * 发送语音消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendVoice {

        /**
         * 语音文件ID
         */
        @JSONField(name = "media_id")
        private String mediaId;
    }

    /**
     * 发送视频消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendVideo {

        /**
         * 视频文件ID
         */
        @JSONField(name = "media_id")
        private String mediaId;
    }

    /**
     * 发送文件消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendFile {

        /**
         * 文件ID
         */
        @JSONField(name = "media_id")
        private String mediaId;
    }

    /**
     * 发送图文链接消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendLink {

        /**
         * 标题，不超过128字节
         */
        private String title;

        /**
         * 描述，不超过512字节
         */
        private String desc;

        /**
         * 点击后跳转的链接，最长2048字节
         */
        private String url;

        /**
         * 缩略图媒体ID
         */
        @JSONField(name = "thumb_media_id")
        private String thumbMediaId;
    }

    /**
     * 发送小程序消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendMiniprogram {

        /**
         * 小程序appid
         */
        private String appid;

        /**
         * 小程序消息标题，最多64字节
         */
        private String title;

        /**
         * 小程序消息封面媒体ID
         */
        @JSONField(name = "thumb_media_id")
        private String thumbMediaId;

        /**
         * 点击消息卡片后进入的小程序页面路径
         */
        private String pagepath;
    }

    /**
     * 发送菜单消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendMsgMenu {

        /**
         * 起始文本，不多于1024字节
         */
        @JSONField(name = "head_content")
        private String headContent;

        /**
         * 菜单项配置，不超过50个
         */
        private List<SendMsgMenuItem> list;

        /**
         * 结束文本，不多于1024字节
         */
        @JSONField(name = "tail_content")
        private String tailContent;
    }

    /**
     * 发送菜单消息项
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendMsgMenuItem {

        /**
         * 菜单类型：click、view、miniprogram、text
         */
        private String type;

        /**
         * 回复菜单项
         */
        private SendMsgMenuClick click;

        /**
         * 超链接菜单项
         */
        private SendMsgMenuView view;

        /**
         * 小程序菜单项
         */
        private SendMsgMenuMiniprogram miniprogram;

        /**
         * 文本菜单项
         */
        private SendMsgMenuText text;
    }

    /**
     * 发送菜单消息的回复菜单项
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendMsgMenuClick {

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
     * 发送菜单消息的超链接菜单项
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendMsgMenuView {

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
     * 发送菜单消息的小程序菜单项
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendMsgMenuMiniprogram {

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
     * 发送菜单消息的文本菜单项
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendMsgMenuText {

        /**
         * 文本内容
         */
        private String content;

        /**
         * 内容后面是否不换行：0-换行，1-不换行，默认为0
         */
        @JSONField(name = "no_newline")
        private Integer noNewline;
    }

    /**
     * 发送地理位置消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendLocation {

        /**
         * 位置名
         */
        private String name;

        /**
         * 地址详情说明
         */
        private String address;

        /**
         * 纬度，范围为-90到90
         */
        private Double latitude;

        /**
         * 经度，范围为-180到180
         */
        private Double longitude;
    }

    /**
     * 发送获客链接消息
     *
     * @author yaosh
     * @date 2026-12-31
     */
    @Data
    public static class SendCaLink {

        /**
         * 通过获客助手创建的获客链接
         */
        @JSONField(name = "link_url")
        private String linkUrl;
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
