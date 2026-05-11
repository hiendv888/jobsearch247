package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;

@Entity
@Table(name = "service_package")
@Data
public class ServicePackage implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @Column(name = "code")
//    private String code;
//
//    @Column(name = "duration")
//    private Integer duration;
//
//    @Column(name = "price")
//    private Integer price;

    @Column(name = "location_id")
    private Integer locationId;

    @Column(name = "location_name")
    private String locationName;

//    @Column(name = "infor")
//    private String infor;

    @Column(name = "items")
    private String items;

    @Column(name = "status")
    private Integer status;

    @Column(name = "created_time")
    private Date createdTime;

    @Transient
    private Long servicePackageId;

    public enum Status {
        ACTIVE(1), INACTIVE(0);
        private Integer value;

        Status(Integer value) {
            this.value = value;
        }

        public Integer value() {
            return value;
        }
    }

    public enum ServicePackageType {
        ALL(BigInteger.valueOf(999L));
        private BigInteger servicePackageId;

        ServicePackageType(BigInteger servicePackageId) {
            this.servicePackageId = servicePackageId;
        }

        public BigInteger servicePackageId() {
            return this.servicePackageId;
        }
    }

    public enum RealDurationType {
        ONE_MONTHS(3, "ngày", 72, false),
        THREE_MONTHS(7, "ngày", 168, false),
        SIX_MONTHS(15, "ngày", 360, true),
        TWENTY_FOURS(30, "ngày", 720, false);
        private Integer number;
        private String unit;
        private Integer hours;
        private boolean isDefault;

        RealDurationType(Integer number, String unit, Integer hours, boolean isDefault) {
            this.number = number;
            this.unit = unit;
            this.hours = hours;
            this.isDefault = isDefault;
        }

        public Integer getNumber() {
            return this.number;
        }

        public String getUnit() {
            return this.unit;
        }

        public Integer getHours() {
            return this.hours;
        }

        public boolean isDefault() {
            return this.isDefault;
        }

    }

    public enum TryDurationType {
        ONE_HOURS(1, "giờ", 1, false),
        THREE_HOURS(3, "giờ", 3, true),
        FIVE_HOURS(5, "giờ", 5, false),
        SEVEN_HOURS(7, "giờ", 7, false),
        NINE_HOURS(9, "giờ", 9, false),
        TWELVE_HOURS(12, "giờ", 12, false);
        private Integer number;
        private String unit;
        private Integer hours;
        private boolean isDefault;

        TryDurationType(Integer number, String unit, Integer hours, boolean isDefault) {
            this.number = number;
            this.unit = unit;
            this.hours = hours;
            this.isDefault = isDefault;
        }

        public Integer getNumber() {
            return this.number;
        }

        public String getUnit() {
            return this.unit;
        }

        public Integer getHours() {
            return this.hours;
        }

        public boolean isDefault() {
            return this.isDefault;
        }
    }
}
