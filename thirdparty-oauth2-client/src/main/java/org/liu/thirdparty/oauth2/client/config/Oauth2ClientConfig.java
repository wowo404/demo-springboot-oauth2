package org.liu.thirdparty.oauth2.client.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.security.oauth2.resource.DefaultUserInfoRestTemplateFactory;
import org.springframework.boot.autoconfigure.security.oauth2.resource.UserInfoRestTemplateCustomizer;
import org.springframework.boot.autoconfigure.security.oauth2.resource.UserInfoRestTemplateFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.OAuth2ClientContext;
import org.springframework.security.oauth2.client.OAuth2RestTemplate;
import org.springframework.security.oauth2.client.resource.OAuth2ProtectedResourceDetails;
import org.springframework.security.oauth2.client.token.AccessTokenProvider;
import org.springframework.security.oauth2.client.token.AccessTokenProviderChain;
import org.springframework.security.oauth2.client.token.grant.code.AuthorizationCodeAccessTokenProvider;
import org.springframework.security.oauth2.client.token.grant.password.ResourceOwnerPasswordAccessTokenProvider;
import org.springframework.security.oauth2.client.token.grant.password.ResourceOwnerPasswordResourceDetails;

import java.util.Arrays;
import java.util.List;

/**
 * @Author lzs
 * @Date 2022/8/25 15:29
 **/
@Configuration
public class Oauth2ClientConfig {

    @Value("${security.oauth2.client.grant-type}")
    private String grantType;

    @Bean
    public OAuth2RestTemplate oAuth2RestTemplate(UserInfoRestTemplateFactory userInfoRestTemplateFactory) {
        return userInfoRestTemplateFactory.getUserInfoRestTemplate();
    }

    @Bean
    public UserInfoRestTemplateCustomizer restTemplateCustomizer() {
        //密码模式只能先访问client端的/login?username=xx&password=xx，不需要再单独定义requestEnhancer，
        // 因为ResourceOwnerPasswordAccessTokenProvider.getParametersForTokenRequest方法第58行已经做了这个事

//        DefaultRequestEnhancer requestEnhancer = new DefaultRequestEnhancer();
//        requestEnhancer.setParameterIncludes(Arrays.asList("username", "password"));
        ResourceOwnerPasswordAccessTokenProvider passwordProvider = new ResourceOwnerPasswordAccessTokenProvider();
//        passwordProvider.setTokenRequestEnhancer(requestEnhancer);
        AccessTokenProvider accessTokenProvider = new AccessTokenProviderChain(Arrays.<AccessTokenProvider>asList(
                new AuthorizationCodeAccessTokenProvider(), passwordProvider));
        //不需要配置ImplicitAccessTokenProvider,ClientCredentialsAccessTokenProvider
        //implicit模式只应用在纯静态页面
        //client_credentials模式不是使用在web application中
        return template -> template.setAccessTokenProvider(accessTokenProvider);
    }

    @Bean
    @ConfigurationProperties(prefix = "security.oauth2.client")
    @ConditionalOnProperty(prefix = "security.oauth2.client", name = "grant-type", havingValue = "password")
    public ResourceOwnerPasswordResourceDetails passwordResourceDetails() {
        return new ResourceOwnerPasswordResourceDetails();
    }

    //implicit模式只应用在纯静态页面，此处保留注释代码仅用来学习
    //为什么implicit模式下ImplicitAccessTokenProvider.obtainAccessToken方法里要调用父类retrieveToken方法，
    // 父类retrieveToken方法使用restTemplate请求的是accessTokenUri接口，这一定不会成功，因为缺少了grant_type参数，
    // 即使加上了grant_type，accessTokenUri接口也会返回失败（TokenEndpoint.postAccessToken的115行），
    // 那么为什么不直接调用/oauth/authorize呢，难道要开发者将/oauth/authorize配置到security.oauth2.client.access-token-uri吗？
    // 这明显不符合常理啊
    /*@Bean
    @ConfigurationProperties(prefix = "security.oauth2.client")
    @ConditionalOnProperty(prefix = "security.oauth2.client", name = "grant-type", havingValue = "implicit")
    public ImplicitResourceDetails implicitResourceDetails() {
        return new ImplicitResourceDetails();
    }
*/
    //无法同时兼容authorize_code模式和client_credentials模式
    //client_credentials模式此处不注入，因为此模式不是使用在web application中
    //看默认配置OAuth2RestOperationsConfiguration.ClientCredentialsCondition类中有@ConditionalOnNotWebApplication注解
    //如果要是使用client_credentials模式，不能使用@EnableOAuth2Client或@EnableOAuth2Sso注解
//    @Bean
//    @ConfigurationProperties(prefix = "security.oauth2.client")
//    @ConditionalOnProperty(prefix = "security.oauth2.client", name = "grant-type", havingValue = "client_credentials")
//    public ClientCredentialsResourceDetails clientCredentialsResourceDetails() {
//        return new ClientCredentialsResourceDetails();
//    }

    @Bean
    public UserInfoRestTemplateFactory userInfoRestTemplateFactory(
            ObjectProvider<List<UserInfoRestTemplateCustomizer>> customizers,
            //client_credentials模式下OAuth2RestOperationsConfiguration.SingletonScopedConfiguration类有自动配置
// ClientCredentialsResourceDetails和DefaultOAuth2ClientContext，ClientCredentialsResourceDetails类型的bean名称是oauth2RemoteResource，
// 跟OAuth2ProtectedResourceDetailsConfiguration类下配置的AuthorizationCodeResourceDetails类型的bean名称是一样的，
// 也就是说此处的配置是无法同时兼容authorization_code模式和client_credentials模式
            @Qualifier("oauth2RemoteResource") ObjectProvider<OAuth2ProtectedResourceDetails> oauth2RemoteResource,
            @Qualifier("passwordResourceDetails") ObjectProvider<OAuth2ProtectedResourceDetails> passwordResourceDetails,
//            @Qualifier("implicitResourceDetails") ObjectProvider<OAuth2ProtectedResourceDetails> implicitResourceDetails,
            ObjectProvider<OAuth2ClientContext> oauth2ClientContext) {
        if (null != passwordResourceDetails.getIfAvailable() && passwordResourceDetails.getObject().getGrantType().equals(grantType)) {
            return new DefaultUserInfoRestTemplateFactory(customizers, passwordResourceDetails, oauth2ClientContext);
        }
        //implicit模式只应用在纯静态页面，此处保留注释代码仅用来学习
//        else if (null != implicitResourceDetails.getIfAvailable() && implicitResourceDetails.getObject().getGrantType().equals(grantType)) {
//            return new DefaultUserInfoRestTemplateFactory(customizers, implicitResourceDetails, oauth2ClientContext);
//        }
        //client_credentials模式和authorization_code模式是互斥的，会自动注入相同名称不同类型的bean
        return new DefaultUserInfoRestTemplateFactory(customizers, oauth2RemoteResource, oauth2ClientContext);
    }

}
