package cn.kmbeast.utils;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 支付宝支付工具类
 */
@Component
public class PayUtil {
    private static final Logger log = LoggerFactory.getLogger(PayUtil.class);

    // 支付宝网关，默认为沙箱环境
    @Value("${alipay.gateway-url:https://openapi-sandbox.dl.alipaydev.com/gateway.do}")
    private String gatewayUrl;

    // 应用ID
    @Value("${alipay.app-id}")
    private String appId;

    // 应用私钥
    @Value("${alipay.app-private-key}")
    private String appPrivateKey;

    // 支付宝公钥
    @Value("${alipay.alipay-public-key}")
    private String alipayPublicKey;

    // 编码格式
    private static final String CHARSET = "UTF-8";
    
    // 返回格式
    private static final String FORMAT = "JSON";
    
    // 签名方式
    private static final String SIGN_TYPE = "RSA2";
    
    // 支付成功后的异步通知地址
    @Value("${alipay.notify-url}")
    private String notifyUrl;
    
    // 支付成功后的同步跳转地址
    @Value("${alipay.return-url}")
    private String returnUrl;

    /**
     * 生成支付表单HTML
     * 
     * @param orderNo 订单号
     * @param amount 订单金额
     * @param subject 订单标题
     * @param body 订单描述
     * @return 支付表单HTML
     * @throws AlipayApiException 支付宝API异常
     */
    public String createPayForm(String orderNo, BigDecimal amount, String subject, String body) throws AlipayApiException {
        // 获取AlipayClient
        AlipayClient alipayClient = new DefaultAlipayClient(
                gatewayUrl, appId, appPrivateKey, FORMAT, CHARSET, alipayPublicKey, SIGN_TYPE);
        
        // 创建API请求对象
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        
        // 设置回调地址
        request.setNotifyUrl(notifyUrl);
        request.setReturnUrl(returnUrl);
        
        // 构建业务参数
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", orderNo);
        bizContent.put("total_amount", amount.toString());
        bizContent.put("subject", subject);
        bizContent.put("body", body);
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
        
        // 设置业务参数
        request.setBizContent(bizContent.toString());
        
        // 调用SDK生成表单
        String form = alipayClient.pageExecute(request).getBody();
        
        log.info("生成支付表单成功，订单号：{}", orderNo);
        return form;
    }

    /**
     * 查询订单支付状态
     * 
     * @param orderNo 订单号
     * @return 查询结果JSON字符串
     * @throws AlipayApiException 支付宝API异常
     */
    public String queryOrderStatus(String orderNo) throws AlipayApiException {
        // 获取AlipayClient
        AlipayClient alipayClient = new DefaultAlipayClient(
                gatewayUrl, appId, appPrivateKey, FORMAT, CHARSET, alipayPublicKey, SIGN_TYPE);
        
        // 创建查询请求
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        
        // 设置业务参数
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", orderNo);
        request.setBizContent(bizContent.toString());
        
        // 执行查询
        AlipayTradeQueryResponse response = alipayClient.execute(request);
        
        if (response.isSuccess()) {
            log.info("订单查询成功，订单号：{}，交易状态：{}", orderNo, response.getTradeStatus());
        } else {
            log.error("订单查询失败，订单号：{}，错误码：{}，错误信息：{}", 
                    orderNo, response.getCode(), response.getMsg());
        }
        
        return response.getBody();
    }
}
