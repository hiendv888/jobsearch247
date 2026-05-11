package vn.yotel.jobsearch247.api.employer.web.enums;

public enum AuthTypeEnum {
    GUEST("GUEST"), VIP_ACTIVE("VIP_ACTIVE"), VIP_EXPIRED("VIP_EXPIRED");
    private String type;

    AuthTypeEnum(String type) {
        this.type = type;
    }
}
