package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "enterprise")
@Data
public class Enterprise implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String msisdn; // SĐT

    @Column(name = "contact_name")
    private String contactName; // Tên liên hệ

    @Column(name = "company_name")
    private String companyName; // Tên công ty

    private String address; // Địa chỉ

    private String province; // Tỉnh thành

    private String district; // Quận huyện

    @Column(name = "job_type")
    private String jobType; // Loại việc, ngành nghề

    @Column(name = "title_post")
    private String titlePost; // Tiêu đề post

    private String salary; // Lương

    @Column(name = "salary_type")
    private String salaryType; // Hình thức trả lương

    @Column(name = "work_time_type")
    private String workTimeType; // Thời gian làm việc

    private String experience; // Kinh nghiệm

    @Column(name = "need_gender")
    private String needGender; // Giới tính cần tuyển

    @Column(name = "amount_need")
    private String amountNeed; // Số lượng cần tuyển

    @Column(name = "min_education")
    private String minEducation; // Trình độ học vấn tối thiểu

    private String skill; // Kỹ năng, chứng chỉ

    @Column(name = "min_age")
    private String minAge; // Độ tuổi tối thiểu

    @Column(name = "max_age")
    private String maxAge; // Độ tuổi tối đa

    private String link; // Link post

    @Column(name = "link_long", columnDefinition = "text")
    private String linkLong; // Link post nếu link dài

    @Column(name = "content_post", columnDefinition = "text")
    private String contentPost; // Nội dung post

    private Integer status; // Trạng thái
}
