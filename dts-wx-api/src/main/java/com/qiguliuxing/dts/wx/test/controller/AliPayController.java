package com.qiguliuxing.dts.wx.test.controller;


import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.qiguliuxing.dts.wx.config.AlipayTemplate;
import com.qiguliuxing.dts.wx.entity.Order;
import org.springframework.web.bind.annotation.*;
import com.alipay.easysdk.factory.Factory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝接口
 */
@RestController
@RequestMapping("/alipay")
public class AliPayController {

    @Resource
    AlipayTemplate alipayTemplate;

    @GetMapping(value = "/pay", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String pay(@RequestParam long id) throws AlipayApiException {
        Order order = new Order();
        order.setId(120948748372230L);
        order.setUserId(129904058947L);
        order.setInterfaceInfoId(294389472934L);
        order.setMoney(10.0);
        order.setPaymentMethod("支付宝");
        // 返回的 HTML form 字符串
        return alipayTemplate.pay(order);
    }

    @PostMapping("/notify")
    public String payNotify(HttpServletRequest request) throws Exception {
        System.out.println("========= 支付宝异步回调 =========");

        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            params.put(name, request.getParameter(name));
        }

        // 支付宝验签（使用老 SDK）
        boolean signVerified = AlipaySignature.rsaCheckV1(
                params,
                alipayTemplate.getAlipayPublicKey(),
                alipayTemplate.getCharset(),
                alipayTemplate.getSignType()
        );

        if (signVerified) {
            System.out.println("验签成功！");

            String tradeStatus = params.get("trade_status");

            if ("TRADE_SUCCESS".equals(tradeStatus)) {
                System.out.println("商户订单号: " + params.get("out_trade_no"));
                System.out.println("支付宝交易号: " + params.get("trade_no"));
                System.out.println("付款时间: " + params.get("gmt_payment"));
                System.out.println("付款金额: " + params.get("total_amount"));

                // TODO: 更新数据库订单状态
            }
        } else {
            System.err.println("验签失败！");
        }

        // 必须返回 success，支付宝才能认为回调成功
        return "success";
    }


    @GetMapping("/test")
    public String test(){
        return "success";
    }

    @GetMapping("/return")
    public String returnSuccess(){
        System.out.println("支付成功，开始返回商家页面");
        return "pay_success";
    }

}

