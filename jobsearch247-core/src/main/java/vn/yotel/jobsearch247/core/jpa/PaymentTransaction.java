package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "payment_transaction")
@Data
public class PaymentTransaction implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "location_name")
    private String locationName;

    @Column(name = "service_package_code")
    private String servicePackageCode;

    @Column(name = "service_package_cost")
    private Integer servicePackageCost;

    @Column(name = "created_time")
    private Date createdTime;

    public PaymentTransaction(){}
}
