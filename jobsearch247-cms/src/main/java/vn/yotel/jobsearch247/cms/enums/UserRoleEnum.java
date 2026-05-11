package vn.yotel.jobsearch247.cms.enums;

public enum UserRoleEnum {
    ROLE_TELESALE(4L, "ROLE_TELESALE"), ROLE_EMPLOYER(5L, "ROLE_EMPLOYER");
    private Long value;
    private String name;

    UserRoleEnum(Long value, String name) {
        this.value = value;
        this.name = name;
    }

    public Long value() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }
}
