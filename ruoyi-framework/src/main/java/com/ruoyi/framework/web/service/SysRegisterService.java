package com.ruoyi.framework.web.service;

import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.RegisterBody;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.user.CaptchaException;
import com.ruoyi.common.exception.user.CaptchaExpireException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.MessageUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.manager.AsyncManager;
import com.ruoyi.framework.manager.factory.AsyncFactory;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.service.ISysVerifyCodeService;

/**
 * 注册校验方法
 * 
 * @author ruoyi-zhongzhou
 */
@Service
public class SysRegisterService
{
    private static final Logger log = LoggerFactory.getLogger(SysRegisterService.class);

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysVerifyCodeService verifyCodeService;

    /** 最大重试次数 */
    private static final int MAX_RETRY_COUNT = 3;

    /**
     * 注册
     */
    public String register(RegisterBody registerBody)
    {
        String msg = "", username = registerBody.getUsername(), password = registerBody.getPassword();
        SysUser sysUser = new SysUser();
        sysUser.setUserName(username);

        // 验证码开关
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        if (captchaEnabled)
        {
            validateCaptcha(username, registerBody.getCode(), registerBody.getUuid());
        }

        if (StringUtils.isEmpty(username))
        {
            msg = "用户名不能为空";
        }
        else if (StringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            msg = "账户长度必须在2到20个字符之间";
        }
        else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (!userService.checkUserNameUnique(sysUser))
        {
            msg = "保存用户'" + username + "'失败，注册账号已存在";
        }
        else
        {
            sysUser.setNickName(username);
            sysUser.setPwdUpdateDate(DateUtils.getNowDate());
            sysUser.setPassword(SecurityUtils.encryptPassword(password));
            boolean regFlag = userService.registerUser(sysUser);
            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.REGISTER, MessageUtils.message("user.register.success")));
            }
        }
        return msg;
    }

    /**
     * 邮箱注册
     * 
     * @param registerBody 注册信息
     * @param registerIp 注册IP
     * @return 结果消息
     */
    public String registerByEmail(RegisterBody registerBody, String registerIp)
    {
        String msg = "";
        String email = registerBody.getEmail();
        String emailCode = registerBody.getEmailCode();
        String password = registerBody.getPassword();
        
        SysUser sysUser = new SysUser();
        sysUser.setEmail(email);
        sysUser.setRegisterType("email");

        // 校验邮箱验证码
        if (StringUtils.isEmpty(email))
        {
            msg = "邮箱不能为空";
        }
        else if (StringUtils.isEmpty(emailCode))
        {
            msg = "验证码不能为空";
        }
        else if (!verifyCodeService.verifyCode(email, ISysVerifyCodeService.TYPE_EMAIL, 
                ISysVerifyCodeService.PURPOSE_REGISTER, emailCode, registerIp))
        {
            msg = "验证码校验失败";
        }
        else if (StringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (!userService.checkEmailUnique(sysUser))
        {
            msg = "保存用户失败，邮箱已被注册";
        }
        else
        {
            // 生成用户名：email前缀 + 随机数
            String username = generateUsername(email);
            sysUser.setUserName(username);
            sysUser.setNickName(username);
            sysUser.setEmailVerifyStatus("1"); // 已验证
            sysUser.setPhonenumberVerifyStatus("0"); // 未验证
            sysUser.setRegisterIp(registerIp);
            sysUser.setPwdUpdateDate(DateUtils.getNowDate());
            sysUser.setPassword(SecurityUtils.encryptPassword(password));
            
            boolean regFlag = userService.registerUser(sysUser);
            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                // 使验证码失效
                verifyCodeService.invalidateCode(email, ISysVerifyCodeService.TYPE_EMAIL, 
                        ISysVerifyCodeService.PURPOSE_REGISTER);
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.REGISTER, MessageUtils.message("user.register.success")));
                log.info("邮箱注册成功: email={}", email);
            }
        }
        return msg;
    }

    /**
     * 手机号注册
     * 
     * @param registerBody 注册信息
     * @param registerIp 注册IP
     * @return 结果消息
     */
    public String registerByPhone(RegisterBody registerBody, String registerIp)
    {
        String msg = "";
        String phonenumber = registerBody.getPhonenumber();
        String smsCode = registerBody.getSmsCode();
        String password = registerBody.getPassword();
        
        SysUser sysUser = new SysUser();
        sysUser.setPhonenumber(phonenumber);
        sysUser.setRegisterType("phone");

        // 校验短信验证码
        if (StringUtils.isEmpty(phonenumber))
        {
            msg = "手机号不能为空";
        }
        else if (StringUtils.isEmpty(smsCode))
        {
            msg = "验证码不能为空";
        }
        else if (!verifyCodeService.verifyCode(phonenumber, ISysVerifyCodeService.TYPE_SMS, 
                ISysVerifyCodeService.PURPOSE_REGISTER, smsCode, registerIp))
        {
            msg = "验证码校验失败";
        }
        else if (StringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (!userService.checkPhoneUnique(sysUser))
        {
            msg = "保存用户失败，手机号已被注册";
        }
        else
        {
            // 生成用户名：phone + 随机数
            String username = generateUsername(phonenumber);
            sysUser.setUserName(username);
            sysUser.setNickName(username);
            sysUser.setEmailVerifyStatus("0"); // 未验证
            sysUser.setPhonenumberVerifyStatus("1"); // 已验证
            sysUser.setRegisterIp(registerIp);
            sysUser.setPwdUpdateDate(DateUtils.getNowDate());
            sysUser.setPassword(SecurityUtils.encryptPassword(password));
            
            boolean regFlag = userService.registerUser(sysUser);
            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                // 使验证码失效
                verifyCodeService.invalidateCode(phonenumber, ISysVerifyCodeService.TYPE_SMS, 
                        ISysVerifyCodeService.PURPOSE_REGISTER);
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.REGISTER, MessageUtils.message("user.register.success")));
                log.info("手机号注册成功: phonenumber={}", phonenumber);
            }
        }
        return msg;
    }

    /**
     * 生成用户名
     * 
     * @param target 邮箱或手机号
     * @return 用户名
     */
    private String generateUsername(String target)
    {
        String prefix;
        if (target.contains("@"))
        {
            // 邮箱：取@前面的部分
            prefix = target.substring(0, target.indexOf("@"));
        }
        else
        {
            // 手机号：取后6位
            prefix = target.length() > 6 ? target.substring(target.length() - 6) : target;
        }
        
        // 清理特殊字符
        prefix = prefix.replaceAll("[^a-zA-Z0-9]", "");
        if (prefix.isEmpty())
        {
            prefix = "user";
        }
        
        // 确保用户名以字母开头（数据库要求）
        if (!Character.isLetter(prefix.charAt(0)))
        {
            prefix = "u" + prefix;
        }
        
        // 限制前缀长度
        if (prefix.length() > 12)
        {
            prefix = prefix.substring(0, 12);
        }
        
        // 生成唯一用户名（使用数据库唯一约束 + 重试机制）
        Random random = new Random();
        for (int i = 0; i < MAX_RETRY_COUNT; i++)
        {
            int suffix = random.nextInt(10000);
            String username = prefix + suffix;
            
            SysUser user = new SysUser();
            user.setUserName(username);
            if (userService.checkUserNameUnique(user))
            {
                return username;
            }
        }
        
        // 兜底：使用时间戳 + 随机数
        String username = prefix + System.currentTimeMillis() % 100000;
        return username;
    }

    /**
     * 校验验证码
     * 
     * @param username 用户名
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public void validateCaptcha(String username, String code, String uuid)
    {
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
        String captcha = redisCache.getCacheObject(verifyKey);
        redisCache.deleteObject(verifyKey);
        if (captcha == null)
        {
            throw new CaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha))
        {
            throw new CaptchaException();
        }
    }
}
