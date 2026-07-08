package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.SysVerifyCode;

/**
 * 验证码服务接口
 * 
 * @author ruoyi-zhongzhou
 */
public interface ISysVerifyCodeService
{
    /** 验证码状态：未使用 */
    String STATUS_UNUSED = "0";
    /** 验证码状态：已使用 */
    String STATUS_USED = "1";
    /** 验证码状态：已过期 */
    String STATUS_EXPIRED = "2";

    /** 类型：邮箱 */
    String TYPE_EMAIL = "email";
    /** 类型：短信 */
    String TYPE_SMS = "sms";

    /** 用途：注册 */
    String PURPOSE_REGISTER = "register";
    /** 用途：重置密码 */
    String PURPOSE_RESET_PWD = "resetpwd";
    /** 用途：绑定 */
    String PURPOSE_BIND = "bind";

    /** 邮箱验证码有效期（分钟） */
    int EMAIL_CODE_EXPIRE_MINUTES = 30;
    /** 短信验证码有效期（分钟） */
    int SMS_CODE_EXPIRE_MINUTES = 5;
    /** 短信每天发送上限 */
    int SMS_DAILY_LIMIT = 10;

    /**
     * 发送验证码
     * 
     * @param target 目标（邮箱或手机号）
     * @param type 类型（email/sms）
     * @param purpose 用途
     * @param sendIp 发送IP
     * @return 结果消息
     */
    public String sendVerifyCode(String target, String type, String purpose, String sendIp);

    /**
     * 校验验证码
     * 
     * @param target 目标
     * @param type 类型
     * @param purpose 用途
     * @param code 验证码
     * @param verifyIp 验证IP
     * @return 是否有效
     */
    public boolean verifyCode(String target, String type, String purpose, String code, String verifyIp);

    /**
     * 使验证码失效
     * 
     * @param target 目标
     * @param type 类型
     * @param purpose 用途
     */
    public void invalidateCode(String target, String type, String purpose);
}
