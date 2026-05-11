package vn.yotel.jobsearch247.api.employer.web.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.api.employer.web.jpa.OAuthEmployerAccessToken;
import vn.yotel.jobsearch247.api.employer.web.repository.OAuthEmployerAccessTokenRepo;
import vn.yotel.jobsearch247.api.employer.web.service.OAuthEmployerAccessTokenService;

import java.util.List;

@Service("oAuthEmployerAccessTokenService")
public class OAuthEmployerAccessTokenServiceImpl extends GenericBoImpl<OAuthEmployerAccessToken, String> implements OAuthEmployerAccessTokenService {
    @Autowired
    OAuthEmployerAccessTokenRepo oAuthEmployerAccessTokenRepo;

    @Override
    public OAuthEmployerAccessTokenRepo getDAO() {
        return oAuthEmployerAccessTokenRepo;
    }

    @Override
    public OAuthEmployerAccessToken findByTokenId(String tokenId) {
        return oAuthEmployerAccessTokenRepo.findByTokenId(tokenId);
    }

    @Override
    public OAuthEmployerAccessToken findByRefreshToken(String refreshToken) {
        return oAuthEmployerAccessTokenRepo.findByRefreshToken(refreshToken);
    }

    @Override
    public OAuthEmployerAccessToken findByAuthenticationId(String authenticationId) {
        return oAuthEmployerAccessTokenRepo.findByAuthenticationId(authenticationId);
    }

    @Override
    public List<OAuthEmployerAccessToken> findByClientIdAndUserName(String clientId, String userName) {
        return oAuthEmployerAccessTokenRepo.findByClientIdAndUserName(clientId, userName);
    }

    @Override
    public List<OAuthEmployerAccessToken> findByClientId(String clientId) {
        return oAuthEmployerAccessTokenRepo.findByClientId(clientId);
    }

    @Override
    public List<OAuthEmployerAccessToken> findByUserName(String userName) {
        return oAuthEmployerAccessTokenRepo.findByUserName(userName);
    }

    @Override
    public long deleteByRefreshToken(String refreshToken) {
        return oAuthEmployerAccessTokenRepo.deleteByRefreshToken(refreshToken);
    }
}
