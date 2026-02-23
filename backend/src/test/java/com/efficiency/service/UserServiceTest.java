package com.efficiency.service;

import cn.dev33.satoken.stp.StpUtil;
import com.efficiency.dto.request.LoginRequest;
import com.efficiency.dto.request.RegisterRequest;
import com.efficiency.dto.response.UserInfo;
import com.efficiency.entity.User;
import com.efficiency.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("1");
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setEmail("test@example.com");
        testUser.setNickname("Test User");
        testUser.setStatus(1);
        testUser.setLoginType("PASSWORD");
    }

    @Test
    @DisplayName("用户登录成功")
    void loginSuccess() {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password");

        when(userMapper.selectByUsername("testuser")).thenReturn(testUser);
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(() -> StpUtil.login("1")).then(invocation -> null);
            stpUtilMock.when(StpUtil::getTokenValue).thenReturn("test-token");
            stpUtilMock.when(StpUtil::getSession).thenReturn(mock(cn.dev33.satoken.session.SaSession.class));

            UserService.LoginResult result = userService.login(request);

            assertNotNull(result);
            assertEquals("test-token", result.token());
            assertEquals("testuser", result.userInfo().getUsername());
        }
    }

    @Test
    @DisplayName("用户登录失败-用户不存在")
    void loginFailUserNotFound() {
        LoginRequest request = new LoginRequest();
        request.setUsername("nonexistent");
        request.setPassword("password");

        when(userMapper.selectByUsername("nonexistent")).thenReturn(null);

        assertThrows(Exception.class, () -> userService.login(request));
    }

    @Test
    @DisplayName("用户登录失败-密码错误")
    void loginFailWrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        when(userMapper.selectByUsername("testuser")).thenReturn(testUser);
        when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);

        assertThrows(Exception.class, () -> userService.login(request));
    }

    @Test
    @DisplayName("用户注册成功")
    void registerSuccess() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setPassword("password");
        request.setEmail("new@example.com");
        request.setNickname("New User");

        when(userMapper.selectByUsername("newuser")).thenReturn(null);
        when(userMapper.selectByEmail("new@example.com")).thenReturn(null);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId("2");
            return 1;
        });

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(() -> StpUtil.login("2")).then(invocation -> null);
            stpUtilMock.when(StpUtil::getTokenValue).thenReturn("test-token");
            stpUtilMock.when(StpUtil::getSession).thenReturn(mock(cn.dev33.satoken.session.SaSession.class));

            UserService.LoginResult result = userService.register(request);

            assertNotNull(result);
            assertEquals("test-token", result.token());
        }
    }

    @Test
    @DisplayName("用户注册失败-用户名已存在")
    void registerFailUsernameExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setPassword("password");

        when(userMapper.selectByUsername("testuser")).thenReturn(testUser);

        assertThrows(Exception.class, () -> userService.register(request));
    }
}
