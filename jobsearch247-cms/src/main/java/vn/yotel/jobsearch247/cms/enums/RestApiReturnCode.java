package vn.yotel.jobsearch247.cms.enums;

public enum RestApiReturnCode {
    SUCCESS("1"), VALID_ERROR("0"), SYSTEM_ERROR("-1");
    private String value;

    RestApiReturnCode(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }
}
