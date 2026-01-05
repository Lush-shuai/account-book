package com.app.account.service.impl;

import com.app.account.dto.LoginRequest;
import com.app.account.dto.LoginResponse;
import com.app.account.dto.UpdateUserRequest;
import com.app.account.dto.UserDTO;
import com.app.account.entity.User;
import com.app.account.common.exception.BusinessException;
import com.app.account.mapper.UserMapper;
import com.app.account.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;

    @Override
    public LoginResponse login(LoginRequest request) {
        String openid = getOpenidByCode(request.getCode());
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getOpenid, openid)
        );

        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname("微信用户");
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.insert(user);
        }

        LoginResponse response = new LoginResponse();
        response.setToken(generateToken(user.getId()));
        response.setUserInfo(convertToDTO(user));
        return response;
    }

    @Override
    public UserDTO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToDTO(user);
    }

    @Override
    public UserDTO updateUserInfo(Long userId, UpdateUserRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);

        return convertToDTO(user);
    }

    @Override
    public void logout(Long userId) {
        // 清除token逻辑在前端处理
    }

    private String getOpenidByCode(String code) {
        // 实际项目调用微信API获取openid
        return "mock_openid_" + code;
    }

    private String generateToken(Long userId) {
        // 实际项目使用JWT生成token
        return "mock_token_" + userId;
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }
}
