package com.ruoyi.common.core.domain.entity;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 验证码对象 sys_verify_code
 * 
 * @author ruoyi
 */
public class SysVerifyCode extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 验证码ID */
    private Long codeId;

    /** 目标：邮箱/手机号 */
    private String target;

    /** 类型：email/sms */
    private String type;

    /** 验证码 */
    private String code;

    /** 用途：register/resetpwd/bind */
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

    public Long getCodeId()
    {
        return codeId;
    }

    public void setCodeId(Long codeId)
    {
        this.codeId = codeId;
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

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("codeId", getCodeId())
            .append("target", getTarget())
            .append("type", getType())
            .append("code", getCode())
            .append("purpose", getPurpose())
            .append("status", getStatus())
            .append("sendIp", getSendIp())
            .append("verifyIp", getVerifyIp())
            .append("verifyCount", getVerifyCount())
            .append("expireTime", getExpireTime())
            .toString();
    }
}
