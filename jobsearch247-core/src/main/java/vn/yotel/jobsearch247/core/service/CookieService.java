package vn.yotel.jobsearch247.core.service;

public interface CookieService {
    void saveCookieForAccountFb(Long fbAccountId);

    void setCookieForAccountFb(Long fbAccountId);
}
