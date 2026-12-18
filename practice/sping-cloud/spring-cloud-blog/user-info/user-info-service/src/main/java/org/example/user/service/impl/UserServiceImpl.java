package org.example.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.example.blog.api.BlogServiceApi;
import org.example.blog.api.pojo.response.BlogInfoResponse;
import org.example.common.exception.BlogException;
import org.example.common.pojo.Result;
import org.example.common.utils.*;
import org.example.user.api.pojo.UserInfoRegisterRequest;
import org.example.user.api.pojo.request.UserInfoRequest;
import org.example.user.api.pojo.response.UserInfoResponse;
import org.example.user.api.pojo.response.UserLoginResponse;
import org.example.user.constant.Constants;
import org.example.user.convert.BeanConvert;
import org.example.user.dataobject.UserInfo;
import org.example.user.mapper.UserInfoMapper;
import org.example.user.service.UserService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserInfoMapper userInfoMapper;

    @Autowired
    private BlogServiceApi blogServiceApi;

    @Autowired
    private Redis redis;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    private static final long EXPIRE_TIME = 14*24*60*60;
    private static final String USER_PREFIX = "user";

    @Override
    public UserLoginResponse login(UserInfoRequest user) {
        //验证账号密码是否正确
        UserInfo userInfo = queryUSerInfo(user.getUserName());
        if (userInfo==null || userInfo.getId()==null){
            throw new BlogException("用户不存在");
        }
        if (!SecurityUtil.verify(user.getPassword(),userInfo.getPassword())){
            throw new BlogException("用户密码不正确");
        }
        //账号密码正确的逻辑
        Map<String,Object> claims = new HashMap<>();
        claims.put("id", userInfo.getId());
        claims.put("name", userInfo.getUserName());

        String jwt = JWTUtils.genJwt(claims);
        return new UserLoginResponse(userInfo.getId(), jwt);
    }

    private UserInfo queryUSerInfo(String userName) {
        String key = buildKey(userName);
        if (redis.hasKey(key)) {
            //命中redis
            log.info("从redis获取数据key:{}", key);
            String userJson = redis.get(key);
            UserInfo userInfo = JSONUtil.parseJson(userJson, UserInfo.class);
            return userInfo == null ? selectUserInfoByName(userName) : userInfo;
        } else {
            //查询数据库
            log.info("从Mysql获取数据userName:{}", userName);
            UserInfo userInfo = selectUserInfoByName(userName);
            //刷新redis
            redis.set(key, JSONUtil.toJson(userInfo), EXPIRE_TIME);
            return userInfo;
        }
    }

    @Override
    public UserInfoResponse getUserInfo(Integer userId) {
        UserInfoResponse userInfoResponse = new UserInfoResponse();
        UserInfo userInfo = selectUserInfoById(userId);
        BeanUtils.copyProperties(userInfo, userInfoResponse);
        return userInfoResponse;
    }

    @Override
    public UserInfoResponse selectAuthorInfoByBlogId(Integer blogId) {
        UserInfoResponse userInfoResponse = new UserInfoResponse();
        //远程调用

        //1. 根据博客ID, 获取作者ID
        Result<BlogInfoResponse> blogDeatail = blogServiceApi.getBlogDeatail(blogId);
        //2. 根据作者ID, 获取作者信息
        if (blogDeatail == null ||  blogDeatail.getData() == null){
            throw new BlogException("博客不存在");
        }
        UserInfo userInfo = selectUserInfoById(blogDeatail.getData().getUserId());
        BeanUtils.copyProperties(userInfo, userInfoResponse);
        return userInfoResponse;
    }

    @Override
    public Integer register(UserInfoRegisterRequest registerRequest) {
        checkUserInfo(registerRequest);
        UserInfo userInfo = BeanConvert.convertUserInfoByEncrypt(registerRequest);
        try {
            int result = userInfoMapper.insert(userInfo);
            if(result == 1) {
                redis.set(buildKey(userInfo.getUserName()), JSONUtil.toJson(userInfo), EXPIRE_TIME);
                log.info("redis存入数据:{}:{}", userInfo.getUserName(), JSONUtil.toJson(userInfo));
                userInfo.setPassword("null");
                rabbitTemplate.convertAndSend(Constants.USER_EXCHANGE_NAME, "", JSONUtil.toJson(userInfo));
                return userInfo.getId();
            } else {
                throw new BlogException("用户注册失败");
            }
        } catch (Exception e) {
            log.warn("用户注册失败:", e);
            throw new BlogException("用户注册失败");
        }

    }

    private String buildKey(String userName) {
        return redis.buildKey(USER_PREFIX,userName);
    }


    private void checkUserInfo(UserInfoRegisterRequest registerRequest) {
        UserInfo userInfo = selectUserInfoByName(registerRequest.getUserName());
        if(userInfo != null) {
            throw new BlogException("用户名已存在");
        }
        if(!RegexUtil.checkMail(registerRequest.getEmail())) {
            throw new BlogException("邮箱格式不合法");
        }
        if(!RegexUtil.checkURL(registerRequest.getGithubUrl())) {
            throw new BlogException("邮箱格式不合法");
        }
    }

    public UserInfo selectUserInfoByName(String userName) {
        return userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getUserName, userName).eq(UserInfo::getDeleteFlag, 0));
    }
    private UserInfo selectUserInfoById(Integer userId) {
        return userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, userId).eq(UserInfo::getDeleteFlag, 0));
    }
}
