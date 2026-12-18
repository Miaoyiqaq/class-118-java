package org.example.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.system.JavaVersion;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.*;
import org.springframework.core.type.AnnotatedTypeMetadata;

@SpringBootTest
public class ConditionalTest {
    @Autowired
    private JDK17 jdk17;

    @Test
    void test() {
        System.out.println("run....");
    }
}

@Configuration
class AppConfig {
    @Bean
    @Conditional(JDK17Conditional.class)
    public JDK17 jdk17(){
        System.out.println("jdk17,run....");
        return new JDK17();
    }

    @Bean
    @Conditional(JDK21Conditional.class)
    public JDK21 jdk21(){
        System.out.println("jdk21,run....");
        return new JDK21();
    }

}

class JDK17{}

class JDK21{}

class JDK17Conditional implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        return JavaVersion.getJavaVersion().equals(JavaVersion.SEVENTEEN);
    }
}
class JDK21Conditional implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        return JavaVersion.getJavaVersion().equals(JavaVersion.TWENTY_ONE);
    }
}