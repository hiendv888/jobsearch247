package vn.yotel.jobsearch247.api.employer.web.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.api.employer.web.jpa.OAuthEmployerAccessToken;

import java.util.List;


@Repository(value = "oAuthEmployerAccessTokenRepo")
public interface OAuthEmployerAccessTokenRepo extends JpaRepository<OAuthEmployerAccessToken, String> {

    public OAuthEmployerAccessToken findByTokenId(String tokenId);

    public OAuthEmployerAccessToken findByRefreshToken(String refreshToken);

    public OAuthEmployerAccessToken findByAuthenticationId(String authenticationId);

    public List<OAuthEmployerAccessToken> findByClientIdAndUserName(String clientId, String userName);

    public List<OAuthEmployerAccessToken> findByClientId(String clientId);

    public List<OAuthEmployerAccessToken> findByUserName(String userName);

    public long deleteByRefreshToken(String refreshToken);
}
