package com.ruoyi.system.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;

/**
 * 邮件服务
 * 
 * @author ruoyi-zhongzhou
 */
@Service
public class SysEmailService
{
    private static final Logger log = LoggerFactory.getLogger(SysEmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    /**
     * 发送验证码邮件
     * 
     * @param to 收件人邮箱
     * @param code 验证码
     * @param purpose 用途
     * @return 发送结果消息
     */
    public String sendVerifyCode(String to, String code, String purpose)
    {
        try
        {
            String subject = getSubject(purpose);
            String content = getContent(code, purpose);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);

            mailSender.send(message);
            log.info("验证码邮件发送成功: to={}, purpose={}", to, purpose);
            return "发送成功";
        }
        catch (Exception e)
        {
            log.error("验证码邮件发送失败: to={}, error={}", to, e.getClass().getSimpleName());
            throw new ServiceException("邮件发送失败，请稍后重试");
        }
    }

    /**
     * 获取邮件主题
     */
    private String getSubject(String purpose)
    {
        switch (purpose)
        {
            case "register":
                return "【若依中州】注册验证码";
            case "resetpwd":
                return "【若依中州】密码重置验证码";
            case "bind":
                return "【若依中州】绑定邮箱验证码";
            default:
                return "【若依中州】验证码";
        }
    }

    /**
     * 获取邮件内容
     */
    private String getContent(String code, String purpose)
    {
        String action = "注册";
        switch (purpose)
        {
            case "register":
                action = "注册";
                break;
            case "resetpwd":
                action = "重置密码";
                break;
            case "bind":
                action = "绑定邮箱";
                break;
        }
        return String.format(
            "尊敬的用户您好！\n\n" +
            "您正在%s，您的验证码为：\n\n" +
            "【%s】\n\n" +
            "验证码30分钟内有效，请勿泄露给他人。\n" +
            "如果您没有发起此操作，请忽略此邮件。\n\n" +
            "此邮件由系统自动发送，请勿回复。",
            action, code
        );
    }
}
