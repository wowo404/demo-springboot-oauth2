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
import org.springframework.security.oauth2.client.token.DefaultRequestEnhancer;
import org.springframework.security.oauth2.client.token.grant.client.ClientCredentialsAccessTokenProvider;
import org.springframework.security.oauth2.client.token.grant.client.ClientCredentialsResourceDetails;
import org.springframework.security.oauth2.client.token.grant.code.AuthorizationCodeAccessTokenProvider;
import org.springframework.security.oauth2.client.token.grant.implicit.ImplicitAccessTokenProvider;
import org.springframework.security.oauth2.client.token.grant.implicit.ImplicitResourceDetails;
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
        DefaultRequestEnhancer requestEnhancer = new DefaultRequestEnhancer();
        requestEnhancer.setParameterIncludes(Arrays.asList("username", "password"));
        ResourceOwnerPasswordAccessTokenProvider passwordProvider = new ResourceOwnerPasswordAccessTokenProvider();
        passwordProvider.setTokenRequestEnhancer(requestEnhancer);
        AccessTokenProvider accessTokenProvider = new AccessTokenProviderChain(Arrays.<AccessTokenProvider>asList(
                new AuthorizationCodeAccessTokenProvider(), new ImplicitAccessTokenProvider(),
                passwordProvider, new ClientCredentialsAccessTokenProvider()));
        return template -> template.setAccessTokenProvider(accessTokenProvider);
    }

    @Bean
    @ConfigurationProperties(prefix = "security.oauth2.client")
    @ConditionalOnProperty(value = "security.oauth2.client.grant-type", havingValue = "password")
    public ResourceOwnerPasswordResourceDetails passwordResourceDetails() {
        return new ResourceOwnerPasswordResourceDetails();
    }

    @Bean
    @ConfigurationProperties(prefix = "security.oauth2.client")
    @ConditionalOnProperty(value = "security.oauth2.client.grant-type", havingValue = "implicit")
    public ImplicitResourceDetails implicitResourceDetails() {
        return new ImplicitResourceDetails();
    }

    @Bean
    @ConfigurationProperties(prefix = "security.oauth2.client")
    @ConditionalOnProperty(value = "security.oauth2.client.grant-type", havingValue = "client_credentials")
    public ClientCredentialsResourceDetails clientCredentialsResourceDetails() {
        return new ClientCredentialsResourceDetails();
    }

    @Bean
    public UserInfoRestTemplateFactory userInfoRestTemplateFactory(
            ObjectProvider<List<UserInfoRestTemplateCustomizer>> customizers,
            @Qualifier("oauth2RemoteResource") ObjectProvider<OAuth2ProtectedResourceDetails> oauth2RemoteResource,
            @Qualifier("passwordResourceDetails") ObjectProvider<OAuth2ProtectedResourceDetails> passwordResourceDetails,
            @Qualifier("implicitResourceDetails") ObjectProvider<OAuth2ProtectedResourceDetails> implicitResourceDetails,
            @Qualifier("clientCredentialsResourceDetails") ObjectProvider<OAuth2ProtectedResourceDetails> clientCredentialsResourceDetails,
            ObjectProvider<OAuth2ClientContext> oauth2ClientContext) {
        if (passwordResourceDetails.getObject().getGrantType().equals(grantType)) {
            return new DefaultUserInfoRestTemplateFactory(customizers, passwordResourceDetails,
                    oauth2ClientContext);
        } else if (implicitResourceDetails.getObject().getGrantType().equals(grantType)) {
            return new DefaultUserInfoRestTemplateFactory(customizers, implicitResourceDetails,
                    oauth2ClientContext);
        } else if (clientCredentialsResourceDetails.getObject().getGrantType().equals(grantType)) {
            return new DefaultUserInfoRestTemplateFactory(customizers, clientCredentialsResourceDetails,
                    oauth2ClientContext);
        }
        return new DefaultUserInfoRestTemplateFactory(customizers, oauth2RemoteResource,
                oauth2ClientContext);
    }

}
