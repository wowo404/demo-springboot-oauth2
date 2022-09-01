package org.liu.thirdparty.oauth2.client.grant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.resource.OAuth2ProtectedResourceDetails;

import java.util.List;

/**
 * @Author lzs
 * @Date 2022/9/1 17:40
 **/
public class OAuth2ProtectedResourceDetailsHolder {

    private List<OAuth2ProtectedResourceDetails> chain;
    @Value("${security.oauth2.client.grant-type}")
    private String grantType;

    public OAuth2ProtectedResourceDetailsHolder(List<OAuth2ProtectedResourceDetails> chain) {
        this.chain = chain;
    }

    public OAuth2ProtectedResourceDetails match() {
        for (OAuth2ProtectedResourceDetails resourceDetails : chain) {
            if (resourceDetails.getGrantType().equals(grantType)) {
                return resourceDetails;
            }
        }
        throw new RuntimeException("missing config 'security.oauth2.client.grant-type'");
    }

}
