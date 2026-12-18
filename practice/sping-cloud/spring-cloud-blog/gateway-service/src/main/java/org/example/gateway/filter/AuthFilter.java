package org.example.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.example.common.pojo.Result;
import org.example.common.utils.JWTUtils;
import org.example.gateway.properties.AuthWhiteName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
@Slf4j
@Component
public class AuthFilter implements GlobalFilter, Ordered {


    @Autowired
    private AuthWhiteName authWhiteName;
    @Autowired
    ObjectMapper objectMapper;

//    private List<String> whiteNames = List.of("/user/login", "/user/register");
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        if(match(path, authWhiteName.getUrl())){
            return chain.filter(exchange);
        }
        String userToken = request.getHeaders().getFirst("user_token");
        log.info("获取到userToken:{}",userToken);
        if(!StringUtils.hasLength(userToken)) {
            return unauthorizedResponse(exchange, "令牌不能为空");
        }
        //验证token
        Claims claims = JWTUtils.parseJWT(userToken);
        if(claims==null){
            log.warn("令牌验证失败:令牌为空");
            return unauthorizedResponse(exchange, "令牌过期");
        }

        return chain.filter(exchange);
    }

    private boolean match(String path, List<String> url) {
        if(url==null || url.size()==0){
            return false;
        }
        return url.contains(path);
    }

    @SneakyThrows
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String errMsg){
        log.warn("用户认证失败,url:{}", exchange.getRequest().getURI().getPath());
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
//        response.getHeaders().add(HttpHeaders.CONNECTION, MediaType.APPLICATION_JSON_VALUE);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        Result result = Result.fail(errMsg);
        DataBuffer dataBuffer = response.bufferFactory().wrap(objectMapper.writeValueAsBytes(result));
        return response.writeWith(Mono.just(dataBuffer));
    }

    @Override
    public int getOrder() {
        return -100;//越小优先级越高
    }
}
