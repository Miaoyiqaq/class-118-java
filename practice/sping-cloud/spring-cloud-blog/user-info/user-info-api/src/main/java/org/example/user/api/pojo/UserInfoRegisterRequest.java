package org.example.user.api.pojo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class UserInfoRegisterRequest {
    @NotBlank(message = "用户名不能为空")
    @Length(min = 2, max = 16,message = "用户名在2~16字符之间")
    private String userName;

    @NotBlank(message = "密码不能为空")
    @Length(min = 2, max = 16,message = "密码在2~16字符之间")
    private String password;

    private String githubUrl;

    @NotBlank(message = "电子邮箱不能为空")
    private String email;
}
