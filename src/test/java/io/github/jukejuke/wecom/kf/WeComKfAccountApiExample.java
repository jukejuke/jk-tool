package io.github.jukejuke.wecom.kf;

import okhttp3.OkHttpClient;

import java.io.IOException;
import java.util.List;

/**
 * 企业微信获取客服账号列表使用示例
 *
 * @author yaosh
 * @date 2026-12-31
 */
public class WeComKfAccountApiExample {

    /**
     * 演示获取客服账号列表（默认分页、指定分页及错误处理）
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        // 替换为真实的企业微信接口凭证
        String accessToken = "M8UYhNpsFVr3844ieYjQRJFyjfiYG-fbSMymwqWbIUFVhMs1AnH4ufh4sVu9ibuzJzCU5LlYXNy23-Vj-RrklpmKhb1S590mNNDl7bG15fPWfqKbyggfje4y9xkZDUdp5DQhYxkMDdi7v3Gxk69hfTylzpJszM0bglUDXEbyewnPqEUKYYz2KEEzgZkWUn5C8VbAzNQ9F-DoSLL2M27v5w";

        // 创建接口实例，可传入自定义 OkHttpClient
        WeComKfAccountApi api = new WeComKfAccountApi(new OkHttpClient());

        try {
            // 默认分页：offset=0，limit=100
            WeComKfAccountApi.AccountListResponse defaultResponse = api.listAccounts(accessToken);
            printAccounts(defaultResponse);

            // 指定分页：按需翻页获取账号列表
            WeComKfAccountApi.AccountListResponse pageResponse = api.listAccounts(accessToken, 0, 20);
            printAccounts(pageResponse);
        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("请求异常: " + e.getMessage());
        }
    }

    /**
     * 打印客服账号列表响应结果
     *
     * @param response 客服账号列表响应
     */
    private static void printAccounts(WeComKfAccountApi.AccountListResponse response) {
        if (response.getErrcode() == null || response.getErrcode() != 0) {
            System.out.println("获取失败，errcode: " + response.getErrcode()
                    + "，errmsg: " + response.getErrmsg());
            return;
        }
        List<WeComKfAccountApi.Account> accounts = response.getAccountList();
        if (accounts == null || accounts.isEmpty()) {
            System.out.println("客服账号列表为空");
            return;
        }
        System.out.println("获取成功，账号数量: " + accounts.size());
        for (WeComKfAccountApi.Account account : accounts) {
            System.out.println("open_kfid: " + account.getOpenKfid()
                    + "，名称: " + account.getName()
                    + "，头像: " + account.getAvatar()
                    + "，管理权限: " + account.getManagePrivilege());
        }
    }
}
