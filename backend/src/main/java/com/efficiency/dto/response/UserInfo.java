package com.efficiency.dto.response;

import lombok.Data;

@Data
public class UserInfo {

    private String id;
    private String username;
    private String email;
    private String nickname;
    private String avatar;
    private String phone;
    private Integer status;
    private String loginType;
}
