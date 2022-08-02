package org.liu.thirdparty;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 使用一个测试用例来模拟client
 *
 * @Author lzs
 * @Date 2022/7/8 15:47
 **/
@SpringBootTest
public class TestClientCredentials {

    @Autowired
    RestTemplate restTemplate;

    //客户端模式适用于没有前端页面的应用
    @Test
    void testClientCredentials() {
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("client_id", "javaboy");
        map.add("client_secret", "123456");
        map.add("grant_type", "client_credentials");
        Map<String, String> resp = restTemplate.postForObject("http://localhost:8080/oauth/token", map, Map.class);
        System.out.println(resp);
        String access_token = resp.get("access_token");
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + access_token);
        HttpEntity<Object> httpEntity = new HttpEntity<>(headers);
        ResponseEntity<String> entity = restTemplate.exchange("http://localhost:8081/hello", HttpMethod.GET, httpEntity, String.class);
        System.out.println(entity.getBody());
    }

    @Test
    void testRefreshToken() {
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("client_id", "javaboy");
        map.add("client_secret", "123456");
        map.add("grant_type", "refresh_token");
        //拿到refresh_token放入这里
        map.add("refresh_token", "");
        Map<String, String> resp = restTemplate.postForObject("http://localhost:8080/oauth/token", map, Map.class);
        System.out.println(resp);
    }

    @Test
    void testCheckToken() {
        String access_token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJhdWQiOlsicmVzMSJdLCJzY29wZSI6WyJhbGwiXSwiZXhwIjoxNjU5MzQ2ODA3LCJqdGkiOiJhMTNhYTNjOS1kY2RmLTQ1ZGYtYTBkMC1lNTM3ZjBmMjI3NzQiLCJjbGllbnRfaWQiOiJqYXZhYm95In0.z6yD7u4VcI4o0VdzPDHVNTdGetU1kCZu6AtVtfVxNXA";
        String url = "http://localhost:8080/oauth/check_token?token=" + access_token;
        Map<String, String> map = restTemplate.getForObject(url, Map.class);
        System.out.println(map);
    }

}
