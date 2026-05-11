package vn.yotel.jobsearch247.api.employer.web.requestDto;

import lombok.Data;
import org.springframework.data.domain.Sort;

@Data
public class CandidateSearchCommonDto {
    private Long jobId;
    private Integer provinceId;
    private String provinceName;
    private Integer districtId;
    private int page;
    private int pageSize;
    private String sort;
    private boolean saveStatus;

    public enum SortType {
        NEWEST(new Sort(Sort.Direction.DESC, "created_time")),
        OLDEST(new Sort(Sort.Direction.ASC, "created_time"));
        private Sort sort;

        private SortType(Sort sort) {
            this.sort = sort;
        }

        public Sort sort() {
            return this.sort;
        }
    }
}