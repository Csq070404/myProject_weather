package org.csc.myproject_weather.controller;

import org.csc.myproject_weather.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user") // 类统一前缀 /user
public class UserController {

    @Resource
    private UserService userService;

    // 仅写/login，全局context-path自动拼接/api
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginDTO dto) {
        String username = dto.getUsername();
        String password = dto.getPassword();
        System.out.println("【后端接收JSON账号】" + username + " 密码：" + password);
        boolean ok = userService.checkLogin(username, password);

        Map<String, Object> res = new HashMap<>();
        if (ok) {
            res.put("code", 200);
            res.put("msg", "登录成功");
            res.put("data", "token_" + username);
        } else {
            res.put("code", 500);
            res.put("msg", "账号密码错误");
            res.put("data", null);
        }
        return res;
    }

    // 静态内部DTO
    public static class LoginDTO {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}