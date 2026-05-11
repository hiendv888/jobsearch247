package vn.yotel.jobsearch247.api.employer.web.controller;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.token.ConsumerTokenServices;
import org.springframework.security.oauth2.provider.token.DefaultTokenServices;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.api.employer.config.oauthen2.token.OAuthUtils;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.conextFacade.AuthenticationFacade;
import vn.yotel.jobsearch247.api.employer.web.constant.Constant;
import vn.yotel.jobsearch247.api.employer.web.enums.UserRoleEnum;
import vn.yotel.jobsearch247.api.employer.web.enums.UserStatusEnum;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;
import vn.yotel.jobsearch247.api.employer.web.jpa.EmployerRole;
import vn.yotel.jobsearch247.api.employer.web.jpa.OAuthEmployerAccessToken;
import vn.yotel.jobsearch247.api.employer.web.model.AuthUserData;
import vn.yotel.jobsearch247.api.employer.web.model.ResponseData;
import vn.yotel.jobsearch247.api.employer.web.requestDto.UserNewPasswordDto;
import vn.yotel.jobsearch247.api.employer.web.requestDto.UserRegisterDto;
import vn.yotel.jobsearch247.api.employer.web.service.AuthEmployerService;
import vn.yotel.jobsearch247.api.employer.web.service.AuthUserDataService;
import vn.yotel.jobsearch247.api.employer.web.service.EmployerRoleService;
import vn.yotel.jobsearch247.api.employer.web.service.OAuthEmployerAccessTokenService;
import vn.yotel.jobsearch247.core.jpa.CustomerInfo;
import vn.yotel.jobsearch247.core.service.CustomerInfoService;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import java.util.*;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/auth")
@Slf4j
public class AuthController {
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationFacade authenticationFacade;

    @Autowired
    private DefaultTokenServices defaultTokenServices;

    @Autowired
    private AuthEmployerService authEmployerService;

    @Autowired
    private CustomerInfoService customerInfoService;

    @Autowired
    private EmployerRoleService employerRoleService;

    @Autowired
    private ConsumerTokenServices tokenServices;

    @Autowired
    private AuthUserDataService authUserDataService;

    @Autowired
    private OAuthEmployerAccessTokenService oAuthEmployerAccessTokenService;

    @Transactional
    @RequestMapping(value = "/register", method = {RequestMethod.POST, RequestMethod.OPTIONS})
    public ResponseEntity<ResponseData> registerUserAccount(@RequestBody UserRegisterDto model) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            if (authenticationFacade.getName().isPresent()) {
                return RestResponseBuilder.buildAuthDeny(responseMap);
            }

            String userName = model.getUsername();
            List<EmployerRole> roles = new ArrayList<>();
            if (Strings.isNullOrEmpty(userName)) {
                responseMap.put("username", "Username không được để trống");
                return RestResponseBuilder.buildValidError(responseMap);
            }
            Pattern pattern = Pattern.compile(Constant.REGEX_PHONE, Pattern.CASE_INSENSITIVE);
            userName = userName.trim().toLowerCase();

            if (!pattern.matcher(userName).matches()) {
                responseMap.put("username", "Số điện thoại không đúng định dạng ");
                return RestResponseBuilder.buildValidError(responseMap);
            }
            if (!model.getPassword().equals(model.getRePassword())) {
                responseMap.put("password", "Mật khẩu nhập lại chưa đúng");
                return RestResponseBuilder.buildValidError(responseMap);
            }

            if (authEmployerService.findByUsername(userName) != null) {
                responseMap.put("username", "Username đã tồn tại");
                return RestResponseBuilder.buildValidError(responseMap);
            }

            if (!responseMap.isEmpty()) {
                return RestResponseBuilder.buildValidError(responseMap);
            }

            EmployerRole employerRole = employerRoleService.findOne(UserRoleEnum.ROLE_EMPLOYER.id());
            roles.add(employerRole);

            Date createdDate = new DateTime().toDate();
            String password = model.getPassword();
            String salt = "5876695f8e4e1811";
            String encryptPassword = passwordEncoder.encode(password);
            AuthEmployer authUser = new AuthEmployer();
            authUser.setCreatedDate(createdDate);
            authUser.setModifiedDate(null);
            authUser.setUserName(model.getUsername());
            authUser.setSalt(salt);
            authUser.setPassword(encryptPassword);
            authUser.setStatus(UserStatusEnum.ACTIVE.value());
            authUser.setAuthEmployerRoles(roles);

            CustomerInfo customerInfor = new CustomerInfo();
            customerInfor.setPhoneNumber(userName);
            authEmployerService.create(authUser);
            customerInfor.setUserId(authUser.getId());
            customerInfoService.create(customerInfor);
            return RestResponseBuilder.buildSuccess(responseMap);

        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @Transactional
    @RequestMapping(value = "/login", method = {RequestMethod.POST, RequestMethod.OPTIONS})
    public ResponseEntity<ResponseData> Login(@RequestParam(value = "username", defaultValue = "") String username,
                                              @RequestParam(value = "password", defaultValue = "") String password) {
        Map<String, Object> responseMap = new HashMap<>();
        List<GrantedAuthority> lsAuthorities = new ArrayList<>();
        try {
            if (Strings.isNullOrEmpty(username)) {
                responseMap.put("username", "Bạn chưa nhập username");
                return RestResponseBuilder.buildValidError(responseMap);
            }
            AuthEmployer user = authEmployerService.findByUsername(username);
            if (user != null) {
                List<String> roleNames = employerRoleService.getRolesByUserIdAndStatus(user.getId(), EmployerRole.Status.ACTIVE.value());
                for (String roleName : roleNames) {
                    GrantedAuthority grantedAuthority = new SimpleGrantedAuthority(roleName);
                    lsAuthorities.add(grantedAuthority);
                }
            }
            if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
                responseMap.put("", "Sai tài khoản hoặc mật khẩu");
                return RestResponseBuilder.buildValidError(responseMap);
            }
            if (user.getStatus() == UserStatusEnum.INACTIVE.value()) {
                responseMap.put("", "Tài khoản đã bị khóa. Xin vui lòng liên hệ Admin để được hướng dẫn.");
                return RestResponseBuilder.buildSuccess(responseMap);
            }

            List<OAuthEmployerAccessToken> oAuthEmployerAccessTokens = oAuthEmployerAccessTokenService.findByUserName(username);
            for (OAuthEmployerAccessToken oAuthEmployerAccessToken : oAuthEmployerAccessTokens) {
                oAuthEmployerAccessTokenService.delete(oAuthEmployerAccessToken);
            }
            HashMap<String, String> requestParameters = new HashMap<>();
            OAuth2AccessToken accessToken = OAuthUtils.createAccessToken(user.getUsername(), password, lsAuthorities,
                    requestParameters, defaultTokenServices);
            responseMap.put(OAuth2AccessToken.ACCESS_TOKEN, accessToken.getValue());
            if (accessToken.getExpiresIn() > 0) {
                responseMap.put(OAuth2AccessToken.EXPIRES_IN, accessToken.getExpiresIn());
            }
            responseMap.put(OAuth2AccessToken.TOKEN_TYPE, accessToken.getTokenType());
            if (accessToken.getRefreshToken() != null) {
                responseMap.put(OAuth2AccessToken.REFRESH_TOKEN, accessToken.getRefreshToken().getValue());
            }
            AuthUserData authUserData = authUserDataService.getUserData(user);
            responseMap.put("authUserData", authUserData);
            responseMap.put("authRoles", lsAuthorities);
            return RestResponseBuilder.buildSuccess(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("", e);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @PreAuthorize("hasAnyAuthority('ROLE_TELESALE', 'ROLE_EMPLOYER')")
    @RequestMapping(value = "/logout", method = {RequestMethod.POST, RequestMethod.OPTIONS})
    public ResponseEntity<ResponseData> logout(HttpServletRequest req) {

        try {
            String authorizationValue = req.getHeader("Authorization");
            String tokenId = null;
            if (!StringUtils.isEmpty(authorizationValue)) {
                tokenId = authorizationValue.replace("Bearer", "");
            }
            if (StringUtils.isEmpty(tokenId)) {
                return RestResponseBuilder.buildAuthDeny("");
            }
            tokenServices.revokeToken(tokenId);
            return RestResponseBuilder.buildSuccess(null);
        } catch (Exception e) {
            log.error("", e);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @Transactional
    @RequestMapping(value = "new-password", method = RequestMethod.POST)
    public ResponseEntity<ResponseData> newPassword(
            @RequestBody UserNewPasswordDto userNewPasswordDto) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Optional<String> userNameOptional = authenticationFacade.getName();
            String oldPassword = userNewPasswordDto.getOldPassword();
            String newPassword = userNewPasswordDto.getNewPassword();
            if (StringUtils.isEmpty(oldPassword) || StringUtils.isEmpty(newPassword) ||
                    oldPassword.equals(newPassword)) {
                responseMap.put("valid", "Valid dữ liệu thất bại");
                return RestResponseBuilder.buildValidError(responseMap);
            }
            if (!userNameOptional.isPresent()) {
                responseMap.put("userName", "Xác thực tài khoản thất bại");
                return RestResponseBuilder.buildValidError(responseMap);
            }
            AuthEmployer authUser = authEmployerService.findByUsername(userNameOptional.get());
            if (!passwordEncoder.matches(oldPassword, authUser.getPassword())) {
                responseMap.put("oldPassword", "Sai password");
                return RestResponseBuilder.buildValidError(responseMap);
            }
            String newEncodedPassword = passwordEncoder.encode(newPassword);
            authUser.setPassword(newEncodedPassword);
            authEmployerService.update(authUser);
            return RestResponseBuilder.buildSuccess(null);
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @RequestMapping(value = "get-user-data", method = RequestMethod.POST)
    public ResponseEntity<ResponseData> getUserData() {
        try {
            AuthUserData authUserData = authUserDataService.getUserData();
            return RestResponseBuilder.buildSuccess(authUserData);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }
}