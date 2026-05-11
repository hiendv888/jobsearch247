package vn.yotel.jobsearch247.api.employer.web.requestDto;

import lombok.Data;
import vn.yotel.jobsearch247.core.jpa.CustomerRequire;

@Data
public class CustomerRequireRegisterDto {
    private String fullName;
    private String phoneNumber;
    private String requireType;
    private RequireData requireData;

    @Data
    public class RequireData {
        private Long servicePackageId;
        private String servicePackageCode;
        private Integer locationId;
        private String locationName;
        private Integer duration;
        private Integer price;
        private Integer payment;
        private String captchaImgName;
        private Long captchaId;
        private String captchaValue;
    }

    public CustomerRequireRegisterDto() {
        this.requireData = new RequireData();
        this.requireType = CustomerRequire.RequireType.REGISTER.value();
    }
}
