package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Data;

import java.math.BigInteger;
import java.sql.Timestamp;

@Data
public class CustomerServicePackageDetail {
    private BigInteger id;
    private Integer locationId;
    private String locationName;
    private Integer price;
    private Timestamp lastRegister;
    private Timestamp expired;
    private Integer statusActive;
    private Integer statusResultCode;
    private String statusResultInfo;

    public enum Status {
        INACTIVE(-1, "Không hoạt động"), EXPIRED(0, "Hết hạn"), ACTIVE(1, "Hoạt động");
        private Integer code;
        private String info;

        Status(Integer code, String info) {
            this.code = code;
            this.info = info;
        }

        public Integer code() {
            return this.code;
        }

        public String info() {
            return this.info;
        }
    }
}
