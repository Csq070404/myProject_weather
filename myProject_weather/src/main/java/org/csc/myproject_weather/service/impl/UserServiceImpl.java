package org.csc.myproject_weather.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.csc.myproject_weather.entity.db.User;
import org.csc.myproject_weather.mapper.UserMapper;
import org.csc.myproject_weather.service.UserService;
import org.springframework.stereotype.Service;

@Service
// 泛型：ServiceImpl<Mapper, 实体> 顺序不变，改用标准wrapper写法消除所有符号报错
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public boolean checkLogin(String username, String password) {
        System.out.println("前端传入账号：" + username + "，密码：" + password);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = getBaseMapper().selectOne(wrapper);
        System.out.println("数据库查询到用户：" + user);
        if(user == null){
            System.out.println("数据库无此用户");
            return false;
        }
        System.out.println("数据库存储密码：" + user.getPassword());
        boolean match = password.equals(user.getPassword());
        System.out.println("密码是否匹配：" + match);
        return match;
    }
}