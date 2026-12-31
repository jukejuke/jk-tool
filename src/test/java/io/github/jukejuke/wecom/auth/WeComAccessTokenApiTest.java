package io.github.jukejuke.wecom.auth;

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
 * 企业微信获取 access_token 接口测试
 *
 * @author yaosh
 * @date 2026-12-31
 */
class WeComAccessTokenApiTest {

    private MockWebServer mockWebServer;
    private WeComAccessTokenApi api;

    /**
     * 启动 MockWebServer 并创建指向它的接口实例
     */
    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        api = new WeComAccessTokenApi(new OkHttpClient(), mockWebServer.url("/").toString());
    }

    /**
     * 关闭 MockWebServer
     */
    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    /**
     * 验证正常获取 access_token 时的请求及响应字段映射
     */
    @Test
    void testGetAccessTokenSuccess() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json; charset=utf-8")
                .setBody("{\"errcode\":0,\"errmsg\":\"ok\","
                        + "\"access_token\":\"accesstoken000001\",\"expires_in\":7200}"));

        WeComAccessTokenApi.AccessTokenResponse response =
                api.getAccessToken("ww123456", "secret-abc");

        RecordedRequest request = mockWebServer.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(request);
        assertEquals("GET", request.getMethod());
        assertEquals("/cgi-bin/gettoken", request.getRequestUrl().encodedPath());
        assertEquals("ww123456", request.getRequestUrl().queryParameter("corpid"));
        assertEquals("secret-abc", request.getRequestUrl().queryParameter("corpsecret"));

        assertEquals(Integer.valueOf(0), response.getErrcode());
        assertEquals("ok", response.getErrmsg());
        assertEquals("accesstoken000001", response.getAccessToken());
        assertEquals(Integer.valueOf(7200), response.getExpiresIn());
    }

    /**
     * 验证企业微信业务错误响应按原样返回
     */
    @Test
    void testGetAccessTokenBusinessError() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"errcode\":40001,\"errmsg\":\"invalid credential\"}"));

        WeComAccessTokenApi.AccessTokenResponse response =
                api.getAccessToken("ww123456", "wrong-secret");

        assertEquals(Integer.valueOf(40001), response.getErrcode());
        assertEquals("invalid credential", response.getErrmsg());
        assertNull(response.getAccessToken());
        assertNull(response.getExpiresIn());
    }

    /**
     * 验证非法参数被拒绝且不发出 HTTP 请求
     */
    @Test
    void testInvalidParameters() {
        IllegalArgumentException blankCorpIdException = assertThrows(IllegalArgumentException.class,
                () -> api.getAccessToken("  ", "secret-abc"));
        assertEquals("企业ID不能为空", blankCorpIdException.getMessage());

        IllegalArgumentException nullCorpIdException = assertThrows(IllegalArgumentException.class,
                () -> api.getAccessToken(null, "secret-abc"));
        assertEquals("企业ID不能为空", nullCorpIdException.getMessage());

        IllegalArgumentException blankSecretException = assertThrows(IllegalArgumentException.class,
                () -> api.getAccessToken("ww123456", "  "));
        assertEquals("应用凭证密钥不能为空", blankSecretException.getMessage());

        IllegalArgumentException nullSecretException = assertThrows(IllegalArgumentException.class,
                () -> api.getAccessToken("ww123456", null));
        assertEquals("应用凭证密钥不能为空", nullSecretException.getMessage());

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
                () -> api.getAccessToken("ww123456", "secret-abc"));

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
                () -> api.getAccessToken("ww123456", "secret-abc"));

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
                () -> api.getAccessToken("ww123456", "secret-abc"));

        assertTrue(exception.getMessage().contains("解析企业微信获取access_token响应失败"));
    }
}
