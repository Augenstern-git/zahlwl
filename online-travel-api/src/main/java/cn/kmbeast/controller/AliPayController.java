package cn.kmbeast.controller;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.service.OrderService;
import cn.kmbeast.utils.PayUtil;
import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝支付控制器
 */
@RestController
@RequestMapping("/alipay")
public class AliPayController {
    
    private static final Logger log = LoggerFactory.getLogger(AliPayController.class);
    
    @Resource
    private PayUtil payUtil;
    
    @Resource
    private OrderService orderService;

    @Value("${alipay.alipay-public-key}")
    private String alipayPublicKey;

    @Value("${alipay.charset:UTF-8}")
    private String charset;

    @Value("${alipay.sign-type:RSA2}")
    private String signType;

    /**
     * 生成支付表单
     *
     * @param orderNo 订单号
     * @return 支付表单HTML
     */
    @GetMapping("/pay")
    public Result<String> pay(@RequestParam String orderNo) {
        return orderService.pay(orderNo);
    }

    /**
     * 支付宝异步通知接口
     *
     * @param request HTTP请求
     * @return 处理结果
     */
    @PostMapping("/notify")
    public String notify(HttpServletRequest request) {
        // 获取支付宝POST过来的反馈信息
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        
        try {
            // 验签
            boolean verifyResult = AlipaySignature.rsaCheckV1(
                    params, alipayPublicKey, charset, signType);
            
            if (verifyResult) {
                // 验证成功
                // 获取交易状态
                String tradeStatus = params.get("trade_status");
                // 获取订单号
                String orderNo = params.get("out_trade_no");
                // 获取交易号
                String tradeNo = params.get("trade_no");
                // 获取交易金额
                String amount = params.get("total_amount");
                
                // 判断交易状态
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    // 处理支付成功的订单
                    Result<String> result = orderService.handleAlipayCallback(tradeNo, orderNo, amount);
                    if (result.getSuccess()) {
                        log.info("支付宝异步通知处理成功，订单号：{}", orderNo);
                        return "success";
                    } else {
                        log.error("支付宝异步通知处理失败，订单号：{}，错误：{}", orderNo, result.getMessage());
                    }
                }
            } else {
                log.error("支付宝异步通知验签失败");
            }
        } catch (AlipayApiException e) {
            log.error("支付宝异步通知处理异常", e);
        }
        
        return "fail";
    }

    /**
     * 支付宝同步回调接口
     *
     * @param request HTTP请求
     * @return 跳转页面
     */
    @GetMapping("/return")
    public String returnUrl(HttpServletRequest request) {
        // 获取支付宝GET过来的反馈信息
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        
        try {
            // 验签
            boolean verifyResult = AlipaySignature.rsaCheckV1(
                    params, alipayPublicKey, charset, signType);
            
            if (verifyResult) {
                // 验证成功
                // 获取订单号
                String orderNo = params.get("out_trade_no");
                // 获取交易号
                String tradeNo = params.get("trade_no");
                
                log.info("支付宝同步回调成功，订单号：{}, 交易号：{}", orderNo, tradeNo);
                
                // 直接重定向到前端页面，让前端处理支付结果显示
                // 注意：URL需要按照application.yml中配置的前端地址进行调整
                return "redirect:http://localhost:8080/user/payment/result?orderNo=" + orderNo + "&trade_no=" + tradeNo + "&status=success";
            } else {
                log.error("支付宝同步回调验签失败");
                // 跳转到前端支付失败页面
                return "redirect:http://localhost:8080/user/payment/result?status=fail&message=验签失败";
            }
        } catch (AlipayApiException e) {
            log.error("支付宝同步回调处理异常", e);
            // 跳转到前端支付失败页面
            return "redirect:http://localhost:8080/user/payment/result?status=fail&message=处理异常";
        }
    }

    /**
     * 查询订单支付状态
     *
     * @param orderNo 订单号
     * @return 查询结果
     */
    @GetMapping("/query")
    public Result<String> query(@RequestParam String orderNo) {
        try {
            log.info("查询订单支付状态，订单号：{}", orderNo);
            String result = payUtil.queryOrderStatus(orderNo);
            log.info("订单查询结果：{}", result);
            
            // 检查支付状态并更新订单
            try {
                // 这里简单解析JSON字符串，实际应该使用Jackson或Fastjson等库
                if (result.contains("\"trade_status\":\"TRADE_SUCCESS\"") || 
                    result.contains("\"trade_status\":\"TRADE_FINISHED\"")) {
                    
                    log.info("检测到订单{}已支付成功，尝试更新订单状态", orderNo);
                    
                    // 从响应中提取交易号和金额
                    String tradeNo = extractValueFromJson(result, "trade_no");
                    String amount = extractValueFromJson(result, "total_amount");
                    
                    if (tradeNo != null && amount != null) {
                        // 调用订单服务更新订单状态
                        Result<String> updateResult = orderService.handleAlipayCallback(tradeNo, orderNo, amount);
                        if (updateResult.getSuccess()) {
                            log.info("成功更新订单{}的支付状态", orderNo);
                        } else {
                            log.warn("更新订单{}支付状态失败: {}", orderNo, updateResult.getMessage());
                        }
                    }
                }
            } catch (Exception e) {
                log.error("处理订单状态更新失败", e);
                // 不抛出异常，只记录日志，让查询结果正常返回
            }
            
            return Result.success(result);
        } catch (AlipayApiException e) {
            log.error("查询订单支付状态异常", e);
            return Result.error("查询订单支付状态异常：" + e.getMessage());
        }
    }
    
    /**
     * 从JSON字符串中提取指定字段的值
     * 
     * @param json JSON字符串
     * @param key 要提取的字段名
     * @return 字段值，如果没找到返回null
     */
    private String extractValueFromJson(String json, String key) {
        String pattern = "\"" + key + "\":\"([^\"]+)\"";
        java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = r.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }
}