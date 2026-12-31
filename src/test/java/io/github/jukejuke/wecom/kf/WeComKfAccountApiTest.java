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
 * 企业微信获取客服账号列表接口测试
 *
 * @author yaosh
 * @date 2026-12-31
 */
class WeComKfAccountApiTest {

    private MockWebServer mockWebServer;
    private WeComKfAccountApi api;

    /**
     * 启动 MockWebServer 并创建指向它的接口实例
     */
    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        api = new WeComKfAccountApi(new OkHttpClient(), mockWebServer.url("/").toString());
    }

    /**
     * 关闭 MockWebServer
     */
    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    /**
     * 验证正常获取客服账号列表时的请求及响应字段映射
     */
    @Test
    void testListAccountsSuccess() throws Exception {
        String responseJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"account_list\":["
                + "{\"open_kfid\":\"wkAJ2GCAAASSm4_FhToWMFea0xAFfd3Q\",\"name\":\"咨询客服\","
                + "\"avatar\":\"https://wework.qpic.cn/avatar1\",\"manage_privilege\":false},"
                + "{\"open_kfid\":\"wkSecondAccount\",\"name\":\"售后客服\","
                + "\"avatar\":\"https://wework.qpic.cn/avatar2\",\"manage_privilege\":true}]}";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json; charset=utf-8")
                .setBody(responseJson));

        WeComKfAccountApi.AccountListResponse response = api.listAccounts("test-token", 0, 100);

        RecordedRequest request = mockWebServer.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(request);
        assertEquals("POST", request.getMethod());
        assertEquals("/cgi-bin/kf/account/list", request.getRequestUrl().encodedPath());
        assertEquals("test-token", request.getRequestUrl().queryParameter("access_token"));
        assertNotNull(request.getHeader("Content-Type"));
        assertTrue(request.getHeader("Content-Type").startsWith("application/json"));
        JSONObject requestBody = JSON.parseObject(request.getBody().readUtf8());
        assertEquals(0, requestBody.getIntValue("offset"));
        assertEquals(100, requestBody.getIntValue("limit"));

        assertEquals(Integer.valueOf(0), response.getErrcode());
        assertEquals("ok", response.getErrmsg());
        assertNotNull(response.getAccountList());
        assertEquals(2, response.getAccountList().size());

        WeComKfAccountApi.Account firstAccount = response.getAccountList().get(0);
        assertEquals("wkAJ2GCAAASSm4_FhToWMFea0xAFfd3Q", firstAccount.getOpenKfid());
        assertEquals("咨询客服", firstAccount.getName());
        assertEquals("https://wework.qpic.cn/avatar1", firstAccount.getAvatar());
        assertEquals(Boolean.FALSE, firstAccount.getManagePrivilege());

        WeComKfAccountApi.Account secondAccount = response.getAccountList().get(1);
        assertEquals("wkSecondAccount", secondAccount.getOpenKfid());
        assertEquals("售后客服", secondAccount.getName());
        assertEquals("https://wework.qpic.cn/avatar2", secondAccount.getAvatar());
        assertEquals(Boolean.TRUE, secondAccount.getManagePrivilege());
    }

    /**
     * 验证默认分页重载发送 offset=0、limit=100
     */
    @Test
    void testListAccountsWithDefaultPagination() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"errcode\":0,\"errmsg\":\"ok\",\"account_list\":[]}"));

        WeComKfAccountApi.AccountListResponse response = api.listAccounts("test-token");

        RecordedRequest request = mockWebServer.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(request);
        JSONObject requestBody = JSON.parseObject(request.getBody().readUtf8());
        assertEquals(0, requestBody.getIntValue("offset"));
        assertEquals(100, requestBody.getIntValue("limit"));
        assertEquals(Integer.valueOf(0), response.getErrcode());
        assertNotNull(response.getAccountList());
        assertTrue(response.getAccountList().isEmpty());
    }

    /**
     * 验证企业微信业务错误响应按原样返回
     */
    @Test
    void testListAccountsBusinessError() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"errcode\":40014,\"errmsg\":\"invalid access_token\"}"));

        WeComKfAccountApi.AccountListResponse response = api.listAccounts("bad-token");

        assertEquals(Integer.valueOf(40014), response.getErrcode());
        assertEquals("invalid access_token", response.getErrmsg());
        assertNull(response.getAccountList());
    }

    /**
     * 验证非法参数被拒绝且不发出 HTTP 请求
     */
    @Test
    void testInvalidParameters() {
        IllegalArgumentException blankTokenException = assertThrows(IllegalArgumentException.class,
                () -> api.listAccounts("  "));
        assertEquals("访问令牌不能为空", blankTokenException.getMessage());

        IllegalArgumentException nullTokenException = assertThrows(IllegalArgumentException.class,
                () -> api.listAccounts(null));
        assertEquals("访问令牌不能为空", nullTokenException.getMessage());

        IllegalArgumentException offsetException = assertThrows(IllegalArgumentException.class,
                () -> api.listAccounts("test-token", -1, 100));
        assertEquals("分页偏移量不能小于0", offsetException.getMessage());

        IllegalArgumentException zeroLimitException = assertThrows(IllegalArgumentException.class,
                () -> api.listAccounts("test-token", 0, 0));
        assertEquals("分页大小必须在1到100之间", zeroLimitException.getMessage());

        IllegalArgumentException maxLimitException = assertThrows(IllegalArgumentException.class,
                () -> api.listAccounts("test-token", 0, 101));
        assertEquals("分页大小必须在1到100之间", maxLimitException.getMessage());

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

        IOException exception = assertThrows(IOException.class, () -> api.listAccounts("test-token"));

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

        IOException exception = assertThrows(IOException.class, () -> api.listAccounts("test-token"));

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

        IOException exception = assertThrows(IOException.class, () -> api.listAccounts("test-token"));

        assertTrue(exception.getMessage().contains("解析企业微信获取客服账号列表响应失败"));
    }
}
