package vn.yotel.jobsearch247.core.model;

import lombok.Data;
import vn.yotel.jobsearch247.core.jpa.CustomerRequire;

@Data
public class RealRegisterDto {
    private Long registerRequireId;
    private String handlerUser;
    private CustomerRequire.Status payStatus;
}