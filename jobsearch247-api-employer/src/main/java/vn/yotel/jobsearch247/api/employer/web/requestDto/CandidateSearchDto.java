package vn.yotel.jobsearch247.api.employer.web.requestDto;

import lombok.Data;

@Data
public class CandidateSearchDto {
    private String fullName;
    private Long jobId;
    private Integer salaryRangeId;
    private Integer provinceId;
    private Integer districtId;
    private int page;
    private int pageSize;
}
