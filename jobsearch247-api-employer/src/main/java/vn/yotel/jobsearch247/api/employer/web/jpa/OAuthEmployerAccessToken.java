package vn.yotel.jobsearch247.api.employer.web.jpa;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.sql.Timestamp;

@SuppressWarnings("serial")
@Entity
@Table(name = "oauth_employer_access_token")
public class OAuthEmployerAccessToken implements Serializable {
    /**
     * access_token
     */
    @Column(name = "token_id", length = 256, nullable = true)
    @Id
    private String tokenId;

    @Column(name = "authentication_id", length = 256, nullable = true)
    private String authenticationId;

    @Column(name = "user_name", length = 256, nullable = true)
    private String userName;

    @Column(name = "client_id", length = 256, nullable = true)
    private String clientId;

    @Column(name = "refresh_token", length = 256, nullable = true)
    private String refreshToken;

    @Column(name = "created_time", nullable = true)
    private Timestamp createdTime;


    public OAuthEmployerAccessToken() {
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }


    public String getAuthenticationId() {
        return authenticationId;
    }

    public void setAuthenticationId(String authenticationId) {
        this.authenticationId = authenticationId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }


    public String getRefreshToken() {
        return refreshToken;
    }

    public Timestamp getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(Timestamp createdTime) {
        this.createdTime = createdTime;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    @Override
    public String toString() {
        return "OAuthAccessToken [tokenId=" + tokenId + ", authenticationId="
                + authenticationId + ", userName=" + userName + ", clientId="
                + clientId + ", refreshToken=" + refreshToken + "]";
    }

}
