package org.example.common.utils;


import org.junit.jupiter.api.Test;

public class RegexUtilTest {
    @Test
    public void mailTest() {
        String mail = "Miaoyiqaq@outlook.com";
        System.out.println(RegexUtil.checkMail(mail));
    }
}
