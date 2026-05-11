package vn.yotel.jobsearch247.api.employer.web.requestDto;

import lombok.Data;

@Data
public class UserNewPasswordDto {
    private String oldPassword;
    private String newPassword;
}
