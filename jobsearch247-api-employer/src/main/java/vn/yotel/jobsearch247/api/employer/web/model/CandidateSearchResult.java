package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Data;
import org.springframework.data.domain.Page;
import vn.yotel.jobsearch247.api.employer.web.enums.AuthTypeEnum;

@Data
public class CandidateSearchResult {
    private Page<CandidateInfo> candidateBasicPage;
    private AuthTypeEnum authType;
//
//    public enum AuthType {
//        GUEST("GUEST"), VIP_ACTIVE("VIP_ACTIVE"), VIP_EXPIRED("VIP_EXPIRED");
//        private String type;
//
//        AuthType(String type) {
//            this.type = type;
//        }
//    }
}
