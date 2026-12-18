package com.bite.blog.service;

import com.bite.blog.common.pojo.request.UserInfoRequest;
import com.bite.blog.common.pojo.response.UserInfoResponse;
import com.bite.blog.common.pojo.response.UserLoginResponse;

public interface UserService {
    UserLoginResponse login(UserInfoRequest user);

    UserInfoResponse getUserInfo(Integer userId);

    UserInfoResponse selectAuthorInfoByBlogId(Integer blogId);
}
