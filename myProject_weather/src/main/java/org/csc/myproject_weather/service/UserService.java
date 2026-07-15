package org.csc.myproject_weather.service;
import com.baomidou.mybatisplus.extension.service.IService;
import org.csc.myproject_weather.entity.db.User;

public interface UserService extends IService<User> {
    boolean checkLogin(String username, String password);
}