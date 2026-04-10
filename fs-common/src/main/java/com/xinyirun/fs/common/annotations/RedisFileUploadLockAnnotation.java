package com.xinyirun.fs.common.annotations;

import java.lang.annotation.*;

/**
 * 注解
 * @author zhangxh
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface RedisFileUploadLockAnnotation {
}
