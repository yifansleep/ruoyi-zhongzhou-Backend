package com.ruoyi.system.mapper;

import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.common.core.domain.SysVerifyCode;

/**
 * 验证码表 数据层
 * 
 * @author ruoyi-zhongzhou
 */
public interface SysVerifyCodeMapper
{
    /**
     * 插入验证码
     * 
     * @param verifyCode 验证码信息
     * @return 结果
     */
    public int insertVerifyCode(SysVerifyCode verifyCode);

    /**
     * 查询验证码
     * 
     * @param target 目标（邮箱或手机号）
     * @param type 类型
     * @param purpose 用途
     * @param status 状态
     * @return 验证码信息
     */
    public SysVerifyCode selectVerifyCode(@Param("target") String target, 
                                          @Param("type") String type, 
                                          @Param("purpose") String purpose,
                                          @Param("status") String status);

    /**
     * 更新验证码状态
     * 
     * @param id 验证码ID
     * @param status 状态
     * @param verifyIp 验证IP
     * @param useTime 使用时间
     * @return 结果
     */
    public int updateVerifyCodeStatus(@Param("id") Long id, 
                                      @Param("status") String status, 
                                      @Param("verifyIp") String verifyIp,
                                      @Param("useTime") Date useTime);

    /**
     * 增加验证次数
     * 
     * @param id 验证码ID
     * @return 结果
     */
    public int incrementVerifyCount(@Param("id") Long id);

    /**
     * 统计当天发送次数
     * 
     * @param target 目标
     * @param type 类型
     * @param purpose 用途
     * @param beginTime 开始时间
     * @param endTime 结束时间
     * @return 发送次数
     */
    public int countTodaySend(@Param("target") String target,
                              @Param("type") String type,
                              @Param("purpose") String purpose,
                              @Param("beginTime") Date beginTime,
                              @Param("endTime") Date endTime);

    /**
     * 删除过期的验证码
     * 
     * @param expireTime 过期时间
     * @return 结果
     */
    public int deleteExpireVerifyCode(@Param("expireTime") Date expireTime);

    /**
     * 批量删除过期验证码
     * 
     * @param ids ID列表
     * @return 结果
     */
    public int deleteVerifyCodeByIds(Long[] ids);
}
