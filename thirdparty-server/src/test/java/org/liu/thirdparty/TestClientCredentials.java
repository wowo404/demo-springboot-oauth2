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
    void testClientCredentialsPostToCloud() {
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("client_id", "frontend-wx");
        map.add("client_secret", "123456");
        map.add("grant_type", "client_credentials");
        HttpHeaders tokenHeaders = new HttpHeaders();
        tokenHeaders.add("client", "MINIAPP");
        tokenHeaders.add("tenant-id", "1");
        HttpEntity<Object> httpEntity = new HttpEntity<>(map, tokenHeaders);
        ResponseEntity<Map> resp = restTemplate.exchange("http://127.0.0.1:10086/auth-service/oauth/token", HttpMethod.POST, httpEntity, Map.class);
        System.out.println(resp.getBody());

        String access_token = String.valueOf(resp.getBody().get("access_token"));
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + access_token);
        headers.add("client", "MINIAPP");
        headers.add("tenant-id", "1");
        HttpEntity<Object> httpEntity1 = new HttpEntity<>(headers);
        ResponseEntity<String> entity = restTemplate.exchange("http://127.0.0.1:10086/wx-service/wxUser/1", HttpMethod.GET, httpEntity1, String.class);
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
        String access_token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJhdWQiOlsiY2xvdWQtcHJvZHVjdCIsImNsb3VkLXNlYXJjaCIsImNsb3VkLWFkbWluIiwiY2xvdWQtd3giLCJjbG91ZC1wdWJsaWMiLCJjbG91ZC1vcmRlciJdLCJzY29wZSI6WyJhbGwiXSwiZXhwIjoxNjYwNTQyNDc5LCJqdGkiOiJlYWRlOTUyOC0wYmVjLTRhZTUtOWYzNC0wYjZkNDllZjMwZWEiLCJjbGllbnRfaWQiOiJmcm9udGVuZC13eCJ9.oftqedvf6byhZPZXd8orx3O5p_xPWEBr2n7gEyr_S2Y";
        String url = "http://127.0.0.1:10086/auth-service/oauth/check_token?token=" + access_token;
        Map<String, String> map = restTemplate.getForObject(url, Map.class);
        System.out.println(map);
    }

}
