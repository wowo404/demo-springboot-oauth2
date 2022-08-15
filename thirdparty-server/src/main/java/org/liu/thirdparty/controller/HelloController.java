package org.liu.thirdparty.controller;

import org.liu.thirdparty.task.TokenTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * @Author lzs
 * @Date 2022/7/5 9:33
 **/
@Controller
public class HelloController {

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 授权服务器回跳地址
     *
     * @param code  这是authorization_code，拿这个code去授权服务器交换accessToken
     * @param model
     * @return
     */
    @GetMapping("/index.html")
    public String hello(String code, Model model) {
        if (code != null) {
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("code", code);
            map.add("client_id", "javaboy");
            map.add("client_secret", "123456");
            map.add("redirect_uri", "http://localhost:8082/index.html");
            map.add("grant_type", "authorization_code");
            Map<String, String> resp = restTemplate.postForObject("http://localhost:8080/oauth/token", map, Map.class);
            System.out.println(resp);
            String access_token = resp.get("access_token");
            HttpHeaders headers = new HttpHeaders();
            headers.add("Authorization", "Bearer " + access_token);
            HttpEntity<Object> httpEntity = new HttpEntity<>(headers);
            ResponseEntity<String> entity = restTemplate.exchange("http://localhost:8081/admin/hello", HttpMethod.GET, httpEntity, String.class);
            model.addAttribute("msg", entity.getBody());
        }
        return "index";
    }

    @GetMapping("/index2.html")
    public String index2(String code, Model model) {
        if (code != null) {
            HttpHeaders tokenHeaders = new HttpHeaders();
            tokenHeaders.add("client", "PC");
            tokenHeaders.add("tenant-id", "1");
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("code", code);
            map.add("client_id", "thirdparty-app");
            map.add("client_secret", "123456");
            map.add("redirect_uri", "http://localhost:8082/index.html");
            map.add("grant_type", "authorization_code");
            HttpEntity<Object> tokenEntity = new HttpEntity<>(map, tokenHeaders);
            ResponseEntity<Map> resp = restTemplate.exchange("http://localhost:10086/auth-service/oauth/token", HttpMethod.POST, tokenEntity, Map.class);
            System.out.println(resp.getBody());
            String access_token = String.valueOf(resp.getBody().get("access_token"));
            HttpHeaders headers = new HttpHeaders();
            headers.add("Authorization", "Bearer " + access_token);
            HttpEntity<Object> httpEntity = new HttpEntity<>(headers);
            ResponseEntity<String> entity = restTemplate.exchange("http://localhost:10086/admin-service/role/1", HttpMethod.GET, httpEntity, String.class);
            model.addAttribute("msg", entity.getBody());
        }
        return "index";
    }

    @Autowired
    private TokenTask tokenTask;

    @GetMapping("hello2")
    public String hello2(String code, Model model){
        model.addAttribute("msg", tokenTask.getData(code));
        return "index";
    }
}
