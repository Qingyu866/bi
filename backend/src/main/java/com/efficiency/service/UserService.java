package com.efficiency.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.efficiency.common.exception.BusinessException;
import com.efficiency.dto.request.LoginRequest;
import com.efficiency.dto.request.RegisterRequest;
import com.efficiency.dto.response.UserInfo;
import com.efficiency.entity.User;
import com.efficiency.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public LoginResult login(LoginRequest request) {
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getPassword() == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        StpUtil.login(user.getId());

        String token = StpUtil.getTokenValue();

        StpUtil.getSession().set("userInfo", buildUserInfo(user));

        return new LoginResult(token, buildUserInfo(user));
    }

    @Transactional
    public LoginResult register(RegisterRequest request) {
        if (userMapper.selectByUsername(request.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }

        if (request.getEmail() != null && userMapper.selectByEmail(request.getEmail()) != null) {
            throw new BusinessException("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setStatus(1);
        user.setLoginType("PASSWORD");

        userMapper.insert(user);

        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();

        return new LoginResult(token, buildUserInfo(user));
    }

    public UserInfo getCurrentUser() {
        String userId = StpUtil.getLoginIdAsString();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return buildUserInfo(user);
    }

    public UserInfo updateUserInfo(UserInfo userInfo) {
        String userId = StpUtil.getLoginIdAsString();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (userInfo.getNickname() != null) {
            user.setNickname(userInfo.getNickname());
        }
        if (userInfo.getAvatar() != null) {
            user.setAvatar(userInfo.getAvatar());
        }
        if (userInfo.getEmail() != null) {
            User existUser = userMapper.selectByEmail(userInfo.getEmail());
            if (existUser != null && !existUser.getId().equals(userId)) {
                throw new BusinessException("邮箱已被使用");
            }
            user.setEmail(userInfo.getEmail());
        }

        userMapper.updateById(user);
        StpUtil.getSession().set("userInfo", buildUserInfo(user));

        return buildUserInfo(user);
    }

    public void logout() {
        StpUtil.logout();
    }

    public void kickout(String userId) {
        StpUtil.kickout(userId);
    }

    @Transactional
    public void deleteUser(String userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        StpUtil.kickout(userId);
        userMapper.deleteById(userId);
    }

    private UserInfo buildUserInfo(User user) {
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(user, userInfo);
        return userInfo;
    }

    public record LoginResult(String token, UserInfo userInfo) {}
}
