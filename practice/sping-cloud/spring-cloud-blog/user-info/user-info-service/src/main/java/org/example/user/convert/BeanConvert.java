package org.example.user.convert;

import org.example.common.utils.SecurityUtil;
import org.example.user.api.pojo.UserInfoRegisterRequest;
import org.example.user.dataobject.UserInfo;

public class BeanConvert {
    public static UserInfo convertUserInfoByEncrypt(UserInfoRegisterRequest registerRequest) {
        UserInfo userInfo = new UserInfo();
        userInfo.setUserName(registerRequest.getUserName());
        userInfo.setPassword(SecurityUtil.encrypt(registerRequest.getPassword()));
        userInfo.setGithubUrl(registerRequest.getGithubUrl());
        userInfo.setEmail(registerRequest.getEmail());
        return userInfo;
    }
}
