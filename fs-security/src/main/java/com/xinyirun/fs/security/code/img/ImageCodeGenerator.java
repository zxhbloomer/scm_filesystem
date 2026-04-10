package com.xinyirun.fs.security.code.img;

import com.google.code.kaptcha.Producer;
import com.xinyirun.fs.security.code.ValidateCodeGenerator;
import com.xinyirun.fs.security.properties.FsSecurityProperties;

import jakarta.annotation.Resource;
import java.awt.image.BufferedImage;

public class ImageCodeGenerator implements ValidateCodeGenerator {

    private FsSecurityProperties fsSecurityProperties;

    @Resource(name = "captchaProducer")
    private Producer captchaProducer;

    @Resource(name = "captchaProducerMath")
    private Producer captchaProducerMath;

    @Override
    public ImageCode createCode() {
        // 验证码有效时间
        int expireIn = fsSecurityProperties.getCode().getImage().getExpireIn();

        String capStr = null;
        String code = null;
        BufferedImage bi = null;

        if ("math".equals(fsSecurityProperties.getCode().getImage().getCaptchaType())) {
            String capText = captchaProducerMath.createText();
            capStr = capText.substring(0, capText.lastIndexOf("@"));
            code = capText.substring(capText.lastIndexOf("@") + 1);
            bi = captchaProducerMath.createImage(capStr);
        } else if ("char".equals(fsSecurityProperties.getCode().getImage().getCaptchaType())) {
            capStr = code = captchaProducer.createText();
            bi = captchaProducer.createImage(capStr);
        }

        return new ImageCode(bi, code, expireIn);
    }

    public void setFsSecurityProperties(FsSecurityProperties fsSecurityProperties) {
        this.fsSecurityProperties = fsSecurityProperties;
    }
}
