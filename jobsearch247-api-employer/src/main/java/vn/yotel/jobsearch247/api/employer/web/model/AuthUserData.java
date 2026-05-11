package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.List;

@Data
public class AuthUserData {
    private String userName;
    private Long userId;
    private List<AuthServicePackage> authServicePackageList;
    private boolean isVipAccount;
    private boolean isActiveVipAccount;
}
