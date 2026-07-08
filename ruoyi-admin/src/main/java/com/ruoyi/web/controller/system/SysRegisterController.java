package com.ruoyi.web.controller.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.RegisterBody;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.framework.web.service.SysRegisterService;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.service.ISysVerifyCodeService;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 注册验证
 * 
 * @author ruoyi-zhongzhou
 */
@RestController
public class SysRegisterController extends BaseController
{
    @Autowired
    private SysRegisterService registerService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysVerifyCodeService verifyCodeService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public AjaxResult register(@RequestBody RegisterBody user)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String msg = registerService.register(user);
        return StringUtils.isEmpty(msg) ? success() : error(msg);
    }

    /**
     * 发送邮箱验证码
     */
    @PostMapping("/register/sendEmailCode")
    public AjaxResult sendEmailCode(@RequestBody RegisterBody registerBody, HttpServletRequest request)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String email = registerBody.getEmail();
        if (StringUtils.isEmpty(email))
        {
            return error("邮箱不能为空");
        }
        String sendIp = IpUtils.getIpAddr(request);
        String msg = verifyCodeService.sendVerifyCode(email, 
            ISysVerifyCodeService.TYPE_EMAIL, 
            ISysVerifyCodeService.PURPOSE_REGISTER, 
            sendIp);
        return StringUtils.isEmpty(msg) ? success() : error(msg);
    }

    /**
     * 校验邮箱验证码
     */
    @PostMapping("/register/verifyEmailCode")
    public AjaxResult verifyEmailCode(@RequestBody RegisterBody registerBody, HttpServletRequest request)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String email = registerBody.getEmail();
        String emailCode = registerBody.getEmailCode();
        if (StringUtils.isEmpty(email) || StringUtils.isEmpty(emailCode))
        {
            return error("邮箱和验证码不能为空");
        }
        String verifyIp = IpUtils.getIpAddr(request);
        boolean valid = verifyCodeService.verifyCode(email, 
            ISysVerifyCodeService.TYPE_EMAIL, 
            ISysVerifyCodeService.PURPOSE_REGISTER, 
            emailCode, 
            verifyIp);
        return valid ? success() : error("验证码校验失败");
    }

    /**
     * 发送短信验证码
     */
    @PostMapping("/register/sendSmsCode")
    public AjaxResult sendSmsCode(@RequestBody RegisterBody registerBody, HttpServletRequest request)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String phonenumber = registerBody.getPhonenumber();
        if (StringUtils.isEmpty(phonenumber))
        {
            return error("手机号不能为空");
        }
        String sendIp = IpUtils.getIpAddr(request);
        String msg = verifyCodeService.sendVerifyCode(phonenumber, 
            ISysVerifyCodeService.TYPE_SMS, 
            ISysVerifyCodeService.PURPOSE_REGISTER, 
            sendIp);
        return StringUtils.isEmpty(msg) ? success() : error(msg);
    }

    /**
     * 校验手机号验证码
     */
    @PostMapping("/register/verifySmsCode")
    public AjaxResult verifySmsCode(@RequestBody RegisterBody registerBody, HttpServletRequest request)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String phonenumber = registerBody.getPhonenumber();
        String smsCode = registerBody.getSmsCode();
        if (StringUtils.isEmpty(phonenumber) || StringUtils.isEmpty(smsCode))
        {
            return error("手机号和验证码不能为空");
        }
        String verifyIp = IpUtils.getIpAddr(request);
        boolean valid = verifyCodeService.verifyCode(phonenumber, 
            ISysVerifyCodeService.TYPE_SMS, 
            ISysVerifyCodeService.PURPOSE_REGISTER, 
            smsCode, 
            verifyIp);
        return valid ? success() : error("验证码校验失败");
    }

    /**
     * 邮箱唯一性校验
     */
    @GetMapping("/register/checkEmail/{email}")
    public AjaxResult checkEmail(@PathVariable("email") String email)
    {
        if (StringUtils.isEmpty(email))
        {
            return error("邮箱不能为空");
        }
        com.ruoyi.common.core.domain.entity.SysUser user = new com.ruoyi.common.core.domain.entity.SysUser();
        user.setEmail(email);
        boolean unique = userService.checkEmailUnique(user);
        return unique ? success() : error("邮箱已被注册");
    }

    /**
     * 手机号唯一性校验
     */
    @GetMapping("/register/checkPhonenumber/{phonenumber}")
    public AjaxResult checkPhonenumber(@PathVariable("phonenumber") String phonenumber)
    {
        if (StringUtils.isEmpty(phonenumber))
        {
            return error("手机号不能为空");
        }
        com.ruoyi.common.core.domain.entity.SysUser user = new com.ruoyi.common.core.domain.entity.SysUser();
        user.setPhonenumber(phonenumber);
        boolean unique = userService.checkPhoneUnique(user);
        return unique ? success() : error("手机号已被注册");
    }

    /**
     * 邮箱注册
     */
    @PostMapping("/register/email")
    public AjaxResult registerByEmail(@RequestBody RegisterBody registerBody, HttpServletRequest request)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String msg = registerService.registerByEmail(registerBody, IpUtils.getIpAddr(request));
        return StringUtils.isEmpty(msg) ? success() : error(msg);
    }

    /**
     * 手机号注册
     */
    @PostMapping("/register/phone")
    public AjaxResult registerByPhone(@RequestBody RegisterBody registerBody, HttpServletRequest request)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String msg = registerService.registerByPhone(registerBody, IpUtils.getIpAddr(request));
        return StringUtils.isEmpty(msg) ? success() : error(msg);
    }
}
