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
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 企业微信获取会话状态接口测试
 *
 * @author yaosh
 * @date 2026-12-31
 */
class WeComKfServiceStateApiTest {

    private MockWebServer mockWebServer;
    private WeComKfServiceStateApi api;

    /**
     * 启动 MockWebServer 并创建指向它的接口实例
     */
    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        api = new WeComKfServiceStateApi(new OkHttpClient(), mockWebServer.url("/").toString());
    }

    /**
     * 关闭 MockWebServer
     */
    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    /**
     * 验证获取会话状态成功时的请求及响应字段映射
     */
    @Test
    void testGetServiceStateSuccess() throws Exception {
        String responseJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"service_state\":3,"
                + "\"servicer_userid\":\"zhangsan\"}";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json; charset=utf-8")
                .setBody(responseJson));

        WeComKfServiceStateApi.ServiceStateResponse response =
                api.getServiceState("test-token", "wk001", "wm001");

        RecordedRequest request = mockWebServer.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(request);
        assertEquals("POST", request.getMethod());
        assertEquals("/cgi-bin/kf/service_state/get", request.getRequestUrl().encodedPath());
        assertEquals("test-token", request.getRequestUrl().queryParameter("access_token"));
        assertNotNull(request.getHeader("Content-Type"));
        assertTrue(request.getHeader("Content-Type").startsWith("application/json"));
        JSONObject requestBody = JSON.parseObject(request.getBody().readUtf8());
        assertEquals("wk001", requestBody.getString("open_kfid"));
        assertEquals("wm001", requestBody.getString("external_userid"));

        assertEquals(Integer.valueOf(0), response.getErrcode());
        assertEquals("ok", response.getErrmsg());
        assertEquals(Integer.valueOf(3), response.getServiceState());
        assertEquals("zhangsan", response.getServicerUserid());
    }

    /**
     * 验证未分配接待人员时 servicer_userid 为空
     */
    @Test
    void testGetServiceStateWithoutServicer() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"errcode\":0,\"errmsg\":\"ok\",\"service_state\":0}"));

        WeComKfServiceStateApi.ServiceStateResponse response =
                api.getServiceState("test-token", "wk001", "wm001");

        assertEquals(Integer.valueOf(0), response.getErrcode());
        assertEquals(Integer.valueOf(0), response.getServiceState());
        assertNull(response.getServicerUserid());
    }

    /**
     * 验证企业微信业务错误响应按原样返回
     */
    @Test
    void testGetServiceStateBusinessError() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"errcode\":40014,\"errmsg\":\"invalid access_token\"}"));

        WeComKfServiceStateApi.ServiceStateResponse response =
                api.getServiceState("bad-token", "wk001", "wm001");

        assertEquals(Integer.valueOf(40014), response.getErrcode());
        assertEquals("invalid access_token", response.getErrmsg());
        assertNull(response.getServiceState());
    }

    /**
     * 验证非法参数被拒绝且不发出 HTTP 请求
     */
    @Test
    void testInvalidParameters() {
        IllegalArgumentException blankTokenException = assertThrows(IllegalArgumentException.class,
                () -> api.getServiceState("  ", "wk001", "wm001"));
        assertEquals("访问令牌不能为空", blankTokenException.getMessage());

        IllegalArgumentException nullTokenException = assertThrows(IllegalArgumentException.class,
                () -> api.getServiceState(null, "wk001", "wm001"));
        assertEquals("访问令牌不能为空", nullTokenException.getMessage());

        IllegalArgumentException blankOpenKfidException = assertThrows(IllegalArgumentException.class,
                () -> api.getServiceState("test-token", "  ", "wm001"));
        assertEquals("客服账号ID不能为空", blankOpenKfidException.getMessage());

        IllegalArgumentException nullOpenKfidException = assertThrows(IllegalArgumentException.class,
                () -> api.getServiceState("test-token", null, "wm001"));
        assertEquals("客服账号ID不能为空", nullOpenKfidException.getMessage());

        IllegalArgumentException blankExternalUseridException = assertThrows(IllegalArgumentException.class,
                () -> api.getServiceState("test-token", "wk001", "  "));
        assertEquals("微信客户的external_userid不能为空", blankExternalUseridException.getMessage());

        IllegalArgumentException nullExternalUseridException = assertThrows(IllegalArgumentException.class,
                () -> api.getServiceState("test-token", "wk001", null));
        assertEquals("微信客户的external_userid不能为空", nullExternalUseridException.getMessage());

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
                () -> api.getServiceState("test-token", "wk001", "wm001"));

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
                () -> api.getServiceState("test-token", "wk001", "wm001"));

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
                () -> api.getServiceState("test-token", "wk001", "wm001"));

        assertTrue(exception.getMessage().contains("解析企业微信获取会话状态响应失败"));
    }
}
