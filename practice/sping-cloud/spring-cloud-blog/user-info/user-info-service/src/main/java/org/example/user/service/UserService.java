package org.example.user.service;

import org.example.user.api.pojo.UserInfoRegisterRequest;
import org.example.user.api.pojo.request.UserInfoRequest;
import org.example.user.api.pojo.response.UserInfoResponse;
import org.example.user.api.pojo.response.UserLoginResponse;

public interface UserService {
    UserLoginResponse login(UserInfoRequest user);

    UserInfoResponse getUserInfo(Integer userId);

    UserInfoResponse selectAuthorInfoByBlogId(Integer blogId);

    Integer register(UserInfoRegisterRequest registerRequest);
}
