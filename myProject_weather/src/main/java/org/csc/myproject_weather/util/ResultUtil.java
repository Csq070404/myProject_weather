package org.csc.myproject_weather.util;

public class ResultUtil {
    public static <T> Result<T> success(T data){
        Result<T> r=new Result<>();
        r.setCode(200);
        r.setMsg("ok");
        r.setData(data);
        return r;
    }
    public static <T> Result<T> fail(String msg){
        Result<T> r=new Result<>();
        r.setCode(500);
        r.setMsg(msg);
        return r;
    }
}