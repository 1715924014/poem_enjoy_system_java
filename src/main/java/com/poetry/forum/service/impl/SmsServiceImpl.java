package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.common.CodeUtil;
import com.poetry.forum.common.Constants;
import com.poetry.forum.common.RedisUtil;
import com.poetry.forum.entity.SmsCode;
import com.poetry.forum.exception.SmsException;
import com.poetry.forum.mapper.SmsCodeMapper;
import com.poetry.forum.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 短信服务实现类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

    @Autowired
    private SmsCodeMapper smsCodeMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Value("${aliyun.sms.enabled:false}")
    private boolean aliyunSmsEnabled;

    @Value("${aliyun.sms.sign-name:雅韵诗社}")
    private String signName;

    @Value("${aliyun.sms.template-code:SMS_123456789}")
    private String templateCode;

    /**
     * 验证码有效期(秒)
     */
    private static final int CODE_EXPIRE_SECONDS = 300; // 5分钟

    /**
     * 发送频率限制(秒)
     */
    private static final int SEND_LIMIT_SECONDS = 60; // 60秒

    @Override
    public void sendLoginCode(String phone) {
        sendSmsCode(phone, "login");
    }

    @Override
    public void sendBindCode(String phone) {
        sendSmsCode(phone, "bind");
    }

    @Override
    public boolean verifyCode(String phone, String code, String type) {
        log.info("开始验证验证码: phone={}, code={}, type={}", phone, code, type);

        // 1. 先从Redis获取(原文)
        String redisKey = Constants.SMS_CODE_PREFIX + phone + ":" + type;
        Object cachedCode = redisUtil.get(redisKey);

        log.info("Redis中存储的验证码: key={}, value={}", redisKey, cachedCode);

        if (cachedCode != null) {
            boolean valid = code.equals(cachedCode.toString());
            log.info("Redis验证码比对结果: input={}, cached={}, valid={}", code, cachedCode, valid);
            if (valid) {
                // 验证成功后删除验证码
                redisUtil.delete(redisKey);
            }
            return valid;
        }

        // 2. Redis中没有,从数据库获取(加密)
        QueryWrapper<SmsCode> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", phone)
                .eq("type", type)
                .eq("status", 0) // 未使用
                .orderByDesc("created_at")
                .last("LIMIT 1");

        SmsCode smsCode = smsCodeMapper.selectOne(wrapper);

        if (smsCode == null) {
            log.warn("验证码不存在或已过期: phone={}, type={}", phone, type);
            return false;
        }

        // 3. 检查是否过期
        if (smsCode.getExpiredAt().isBefore(LocalDateTime.now())) {
            log.warn("验证码已过期: phone={}, type={}, expiredAt={}",
                    phone, type, smsCode.getExpiredAt());
            return false;
        }

        // 4. 验证加密的验证码
        boolean valid = BCrypt.checkpw(code, smsCode.getCode());

        if (valid) {
            // 验证成功,标记为已使用
            smsCode.setStatus(1);
            smsCodeMapper.updateById(smsCode);
        }

        return valid;
    }

    @Override
    public boolean checkSendLimit(String phone) {
        String limitKey = "sms:limit:" + phone;
        return !redisUtil.hasKey(limitKey);
    }

    /**
     * 发送短信验证码(核心方法)
     *
     * @param phone 手机号
     * @param type  类型
     */
    private void sendSmsCode(String phone, String type) {
        // 1. 检查发送频率
        String limitKey = "sms:limit:" + phone;
        if (redisUtil.hasKey(limitKey)) {
            throw new SmsException("验证码发送过于频繁,请60秒后再试");
        }

        // 2. 生成验证码
        String code = CodeUtil.generateSmsCode();
        log.info("生成验证码: phone={}, code={}, type={}", phone, code, type);

        // 3. 发送短信(开发环境不发送,生产环境发送)
        if (aliyunSmsEnabled) {
            sendSmsToAliyun(phone, code);
        } else {
            log.warn("短信服务未启用,验证码: {}", code);
        }

        // 4. 存储到数据库(加密)
        SmsCode smsCode = new SmsCode();
        smsCode.setPhone(phone);
        smsCode.setCode(BCrypt.hashpw(code, BCrypt.gensalt()));
        smsCode.setType(type);
        smsCode.setStatus(0);
        smsCode.setExpiredAt(LocalDateTime.now().plusSeconds(CODE_EXPIRE_SECONDS));
        smsCodeMapper.insert(smsCode);

        // 5. 存储到Redis(原文,方便验证)
        String redisKey = Constants.SMS_CODE_PREFIX + phone + ":" + type;
        redisUtil.set(redisKey, code, CODE_EXPIRE_SECONDS);

        // 6. 设置发送限制
        redisUtil.set(limitKey, "1", SEND_LIMIT_SECONDS);
    }

    /**
     * 调用阿里云短信服务发送短信
     *
     * @param phone 手机号
     * @param code  验证码
     */
    private void sendSmsToAliyun(String phone, String code) {
        try {
            // TODO: 集成阿里云短信SDK
            // com.aliyun.dysmsapi20170525.Client client = ...;
            // SendSmsRequest request = new SendSmsRequest()
            //     .setSignName(signName)
            //     .setTemplateCode(templateCode)
            //     .setPhoneNumbers(phone)
            //     .setTemplateParam("{\"code\":\"" + code + "\"}");
            // client.sendSms(request);

            log.info("短信已发送: phone={}, code={}", phone, code);
        } catch (Exception e) {
            log.error("发送短信失败: phone={}", phone, e);
            throw new SmsException("短信发送失败,请稍后重试");
        }
    }
}