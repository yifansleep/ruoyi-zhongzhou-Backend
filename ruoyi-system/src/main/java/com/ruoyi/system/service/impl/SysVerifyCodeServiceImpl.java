package com.ruoyi.system.service.impl;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.ruoyi.common.core.domain.SysVerifyCode;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.mapper.SysVerifyCodeMapper;
import com.ruoyi.system.service.SysEmailService;
import com.ruoyi.system.service.SysSmsService;
import com.ruoyi.system.service.ISysVerifyCodeService;

/**
 * 验证码服务实现类
 * 
 * @author ruoyi-zhongzhou
 */
@Service
public class SysVerifyCodeServiceImpl implements ISysVerifyCodeService
{
    private static final Logger log = LoggerFactory.getLogger(SysVerifyCodeServiceImpl.class);

    @Autowired
    private SysVerifyCodeMapper verifyCodeMapper;

    @Autowired
    private SysEmailService emailService;

    @Autowired
    private SysSmsService smsService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /** 验证码错误最大次数 */
    private static final int MAX_VERIFY_COUNT = 5;

    /** 每分钟发送上限 */
    private static final int MINUTE_SEND_LIMIT = 1;

    /**
     * 发送验证码
     */
    @Override
    public String sendVerifyCode(String target, String type, String purpose, String sendIp)
    {
        if (StringUtils.isEmpty(target))
        {
            throw new ServiceException("目标不能为空");
        }
        if (StringUtils.isEmpty(type))
        {
            throw new ServiceException("类型不能为空");
        }

        // 校验发送频率 - 分钟级限制
        String minuteKey = "verify_code:minute:" + type + ":" + purpose + ":" + target;
        Long minuteCount = redisTemplate.opsForValue().increment(minuteKey);
        if (minuteCount != null && minuteCount > MINUTE_SEND_LIMIT)
        {
            throw new ServiceException("发送过于频繁，请稍后再试");
        }
        // 设置分钟级key过期时间
        if (minuteCount != null && minuteCount == 1)
        {
            redisTemplate.expire(minuteKey, 60, TimeUnit.SECONDS);
        }

        // 校验发送频率 - 日级限制
        if (TYPE_SMS.equals(type))
        {
            int count = countTodaySend(target, type, purpose);
            if (count >= SMS_DAILY_LIMIT)
            {
                throw new ServiceException("发送次数超过限制，请明天再试");
            }
        }

        // 生成6位数字验证码
        String code = generateCode();

        // 计算过期时间
        int expireMinutes = TYPE_EMAIL.equals(type) ? EMAIL_CODE_EXPIRE_MINUTES : SMS_CODE_EXPIRE_MINUTES;
        Date expireTime = addMinutes(new Date(), expireMinutes);

        // 保存验证码（带事务）
        saveVerifyCode(target, type, purpose, code, sendIp, expireTime);

        // 发送验证码
        if (TYPE_EMAIL.equals(type))
        {
            return emailService.sendVerifyCode(target, code, purpose);
        }
        else if (TYPE_SMS.equals(type))
        {
            return smsService.sendVerifyCode(target, code, purpose);
        }

        return "发送成功";
    }

    /**
     * 保存验证码（事务方法）
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveVerifyCode(String target, String type, String purpose, String code, String sendIp, Date expireTime)
    {
        SysVerifyCode verifyCode = new SysVerifyCode();
        verifyCode.setTarget(target);
        verifyCode.setType(type);
        verifyCode.setPurpose(purpose);
        verifyCode.setCode(code);
        verifyCode.setStatus(STATUS_UNUSED);
        verifyCode.setSendIp(sendIp);
        verifyCode.setVerifyCount(0);
        verifyCode.setExpireTime(expireTime);
        verifyCode.setCreateTime(new Date());
        verifyCodeMapper.insertVerifyCode(verifyCode);
    }

    /**
     * 校验验证码
     */
    @Override
    public boolean verifyCode(String target, String type, String purpose, String code, String verifyIp)
    {
        if (StringUtils.isEmpty(target) || StringUtils.isEmpty(code))
        {
            return false;
        }

        SysVerifyCode verifyCode = verifyCodeMapper.selectVerifyCode(target, type, purpose, STATUS_UNUSED);
        if (verifyCode == null)
        {
            return false;
        }

        // 检查是否已超过最大验证次数
        if (verifyCode.getVerifyCount() >= MAX_VERIFY_COUNT)
        {
            // 使验证码失效
            verifyCodeMapper.updateVerifyCodeStatus(verifyCode.getId(), STATUS_EXPIRED, verifyIp, new Date());
            return false;
        }

        // 检查是否过期
        if (verifyCode.getExpireTime().before(new Date()))
        {
            // 更新为过期状态
            verifyCodeMapper.updateVerifyCodeStatus(verifyCode.getId(), STATUS_EXPIRED, verifyIp, new Date());
            return false;
        }

        // 检查验证码是否正确
        if (!verifyCode.getCode().equals(code))
        {
            // 增加验证次数
            verifyCodeMapper.incrementVerifyCount(verifyCode.getId());
            return false;
        }

        // 验证成功，更新状态
        verifyCodeMapper.updateVerifyCodeStatus(verifyCode.getId(), STATUS_USED, verifyIp, new Date());
        return true;
    }

    /**
     * 使验证码失效
     */
    @Override
    public void invalidateCode(String target, String type, String purpose)
    {
        SysVerifyCode verifyCode = verifyCodeMapper.selectVerifyCode(target, type, purpose, STATUS_UNUSED);
        if (verifyCode != null)
        {
            verifyCodeMapper.updateVerifyCodeStatus(verifyCode.getId(), STATUS_EXPIRED, null, new Date());
        }
    }

    /**
     * 统计当天发送次数
     */
    private int countTodaySend(String target, String type, String purpose)
    {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date beginTime = cal.getTime();
        Date endTime = new Date();
        return verifyCodeMapper.countTodaySend(target, type, purpose, beginTime, endTime);
    }

    /**
     * 生成6位数字验证码
     */
    private String generateCode()
    {
        int code = (int) ((Math.random() * 9 + 1) * 100000);
        return String.valueOf(code);
    }

    /**
     * 增加分钟数
     */
    private Date addMinutes(Date date, int minutes)
    {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MINUTE, minutes);
        return cal.getTime();
    }
}
