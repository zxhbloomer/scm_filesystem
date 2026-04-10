package com.xinyirun.fs.security.code.sms;


import com.xinyirun.fs.security.code.ValidateCode;
import com.xinyirun.fs.security.code.ValidateCodeGenerator;
import com.xinyirun.fs.security.properties.FsSecurityProperties;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("smsCodeGenerator")
public class SmsCodeGenerator implements ValidateCodeGenerator {

    @Autowired
    private FsSecurityProperties fsSecurityProperties;

    @Override
    public ValidateCode createCode() {
        String code = RandomStringUtils.randomNumeric(fsSecurityProperties.getCode().getSms().getLength());
        return new ValidateCode(code, fsSecurityProperties.getCode().getSms().getExpireIn());
    }
}
