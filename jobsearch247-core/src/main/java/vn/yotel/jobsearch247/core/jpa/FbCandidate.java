package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;
import vn.yotel.jobsearch247.core.helper.FbCandidateHelper;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Entity
@Table(name = "fb_candidate")
@Data
public class FbCandidate implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "gender")
    private Integer gender;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @Column(name = "fb_uid")
    private String FbUId;

    @Column(name = "url_fb_profile", columnDefinition = "TEXT")
    private Long urlFbProfile;

    @Column(name = "avatar_info", columnDefinition = "text")
    private String avatarInfo;

    @Column(name = "province_id")
    private String provinceId;

    @Column(name = "district_id")
    private String districtId;

    @Column(name = "full_address")
    private String fullAddress;

    @Column(name = "salary_rank_id")
    private Integer salaryRankId;

    @Column(name = "info")
    private String info;

    @Column(name = "updated_time")
    private Date updateTime;

    @Column(name = "created_time")
    private Date createdTime;

    public FbCandidate() {

    }

    public static FbCandidate createNew() {
        FbCandidate fbCandidate = new FbCandidate();
        fbCandidate.setCreatedTime(new Date());
        fbCandidate.setUpdateTime(new Date());
        FbCandidateHelper.updateInfo(fbCandidate);
        return fbCandidate;
    }
}
