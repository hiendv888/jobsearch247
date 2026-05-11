package vn.yotel.jobsearch247.api.employer.web.enums;

public enum UserRoleEnum {
    ROLE_TELESALE(1L, "ROLE_TELESALE"), ROLE_EMPLOYER(2L, "ROLE_EMPLOYER");
    private Long id;
    private String name;

    UserRoleEnum(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long id() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }
}
