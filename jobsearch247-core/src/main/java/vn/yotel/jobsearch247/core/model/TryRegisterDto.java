package vn.yotel.jobsearch247.core.model;

import lombok.Data;

@Data
public class TryRegisterDto {
    private String phoneNumber;
    private Long servicePackageId;
    private String servicePackageCode;
    private String handlerUser;
}