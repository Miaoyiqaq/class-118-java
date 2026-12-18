package com.example.springblogdemo.pojo.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class UserRegisterRequest {
    @NotBlank(message = "用户名不能为空")
    @Length(min = 2, max = 10, message = "用户名长度在2到10个字符之间")
    private String userName;

    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 20, message = "密码长度在6到20个字符之间")
    private String password;

    // 非必填,GitHub地址允许为空字符串
    @Length(max = 128, message = "GitHub地址不能超过128个字符")
    @Pattern(regexp = "^$|^https?://\\S+$", message = "GitHub地址需以http://或https://开头")
    private String githubUrl;

    @NotBlank(message = "邮箱地址不能为空")
    @Email(message = "邮箱地址格式不正确")
    @Length(max = 128, message = "邮箱地址不能超过128个字符")
    private String email;
}
