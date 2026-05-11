package vn.yotel.jobsearch247.api.employer.web.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.api.employer.web.jpa.OAuthEmployerAccessToken;

import java.util.List;

public interface OAuthEmployerAccessTokenService extends GenericBo<OAuthEmployerAccessToken, String> {
    OAuthEmployerAccessToken findByTokenId(String tokenId);

    OAuthEmployerAccessToken findByRefreshToken(String refreshToken);

    OAuthEmployerAccessToken findByAuthenticationId(String authenticationId);

    List<OAuthEmployerAccessToken> findByClientIdAndUserName(String clientId, String userName);

    List<OAuthEmployerAccessToken> findByClientId(String clientId);

    List<OAuthEmployerAccessToken> findByUserName(String userName);

    long deleteByRefreshToken(String refreshToken);
}