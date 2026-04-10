package com.xinyirun.fs.framework.exception.handler;

import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.ResultUtil;
import com.xinyirun.fs.common.enums.ApiResultEnum;
import com.xinyirun.fs.common.enums.ResultEnum;
import com.xinyirun.fs.common.exception.UpdateErrorException;
import com.xinyirun.fs.common.exception.api.ApiBusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * @author zxh
 */
@ControllerAdvice
@Slf4j
public class GlobalDefaultExceptionHandler {

    /**
     * 其他的错误
     * @param request
     * @param response
     * @param e
     * @return
     */
    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public ResponseEntity<Object> defaultExceptionHandler(HttpServletRequest request, HttpServletResponse response, Exception e){
        log.error("错误信息：",e);
//        if (request.getServletPath().indexOf("/api/service/") >=0) {
//            // 代办是api端发起的
//        }
        if(e instanceof ApiBusinessException){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    ApiResultUtil.NG(
                            ((ApiBusinessException) e).getEnumData(),
                            ((ApiBusinessException) e).getMessage(),
                            request)
            );
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    ApiResultUtil.NG(
                            ApiResultEnum.UNKONW_ERROR,
                            e.getMessage(),
                            request)
            );
        }
    }

    /**
     * 更新出错时，设置返回的head，body
     * @param request
     * @param response
     * @param e
     * @return
     */
    @ExceptionHandler(value = UpdateErrorException.class)
    @ResponseBody
    public ResponseEntity<Object> updateErrorExceptionHandler(HttpServletRequest request, HttpServletResponse response, Exception e){
        log.error("错误信息：",e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ResultUtil.NG(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ResultEnum.SYSTEM_ERROR,
                e,
                e.getMessage(),
                request)
        );
    }
}
