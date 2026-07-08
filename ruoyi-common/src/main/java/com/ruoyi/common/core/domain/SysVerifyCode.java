package com.ruoyi.common.core.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 验证码表 sys_verify_code
 * 
 * @author ruoyi-zhongzhou
 */
public class SysVerifyCode
{
    /** 验证码ID */
    private Long id;

    /** 目标（邮箱或手机号） */
    private String target;

    /** 验证码类型：email-邮箱，sms-短信 */
    private String type;

    /** 验证码 */
    private String code;

    /** 用途：register-注册，resetpwd-重置密码，bind-绑定 */
    private String purpose;

    /** 状态（0未使用 1已使用 2已过期） */
    private String status;

    /** 发送IP */
    private String sendIp;

    /** 验证IP */
    private String verifyIp;

    /** 验证次数 */
    private Integer verifyCount;

    /** 过期时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 使用时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date useTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getTarget()
    {
        return target;
    }

    public void setTarget(String target)
    {
        this.target = target;
    }

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public String getCode()
    {
        return code;
    }

    public void setCode(String code)
    {
        this.code = code;
    }

    public String getPurpose()
    {
        return purpose;
    }

    public void setPurpose(String purpose)
    {
        this.purpose = purpose;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getSendIp()
    {
        return sendIp;
    }

    public void setSendIp(String sendIp)
    {
        this.sendIp = sendIp;
    }

    public String getVerifyIp()
    {
        return verifyIp;
    }

    public void setVerifyIp(String verifyIp)
    {
        this.verifyIp = verifyIp;
    }

    public Integer getVerifyCount()
    {
        return verifyCount;
    }

    public void setVerifyCount(Integer verifyCount)
    {
        this.verifyCount = verifyCount;
    }

    public Date getExpireTime()
    {
        return expireTime;
    }

    public void setExpireTime(Date expireTime)
    {
        this.expireTime = expireTime;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Date getUseTime()
    {
        return useTime;
    }

    public void setUseTime(Date useTime)
    {
        this.useTime = useTime;
    }
}
