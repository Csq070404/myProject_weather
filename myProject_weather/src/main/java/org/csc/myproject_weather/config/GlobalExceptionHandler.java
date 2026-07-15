package org.csc.myproject_weather.config;

import org.csc.myproject_weather.util.Result;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public Result<?> error(Exception e){
        e.printStackTrace();
        return null;
    }
}