package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "fb_recruiter")
@Data
public class FbRecruiter implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "gender")
    private int gender;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @Column ( name = "fb_uid")
    private String FbUId;

    @Column ( name = "url_fb_profile", columnDefinition="TEXT")
    private Long urlFbProfile;

    @Column(name = "province_id")
    private String provinceId;

    @Column(name = "district_id")
    private String districtId;

    @Column(name = "full_address")
    private String fullAddress;

    @Column(name = "salary_rank_id")
    private int salaryRankId;

    @Column(name = "updated_time")
    private Date updateTime;

    @Column(name = "created_time")
    private Date createdTime;

    public static FbRecruiter createRecruiter() {
        FbRecruiter fbRecruiter = new FbRecruiter();
        fbRecruiter.setCreatedTime(new Date());
        fbRecruiter.setUpdateTime(new Date());
        return fbRecruiter;
    }
}
