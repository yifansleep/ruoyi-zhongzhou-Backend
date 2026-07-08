package com.ruoyi.system.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 短信服务（预留接口）
 * 
 * @author ruoyi-zhongzhou
 */
@Service
public class SysSmsService
{
    private static final Logger log = LoggerFactory.getLogger(SysSmsService.class);

    /**
     * 发送验证码短信
     * 
     * @param phone 收件人手机号
     * @param code 验证码
     * @param purpose 用途
     * @return 发送结果消息
     */
    public String sendVerifyCode(String phone, String code, String purpose)
    {
        // TODO: 集成真实的短信服务商（如阿里云、腾讯云等）
        // 当前为预留接口，直接返回成功，实际使用时替换为真实实现
        
        log.info("短信验证码发送（预留接口）: phone={}, code={}, purpose={}", phone, code, purpose);
        
        // 模拟发送成功
        // 实际实现需要：
        // 1. 调用短信服务商API
        // 2. 处理发送结果
        // 3. 记录发送日志
        
        return "发送成功";
    }
}
