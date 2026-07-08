package com.campusbeast.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.user.entity.User;

public interface UserService extends IService<User> {

    User getByUsername(String username);

}