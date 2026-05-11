package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.PartnerFbGroupPost;
import vn.yotel.jobsearch247.core.model.BaseChoice;

import java.util.Date;
import java.util.List;

public interface PartnerFGPService extends GenericBo<PartnerFbGroupPost, Long> {

    Page<Object[]> getPagePartnerFGP(Date fromDate, Date toDate, Long par_id, Long fbPostId, Integer status, Pageable pageable);

    List<BaseChoice> getListUserRoleForChoices(Long role);

    PartnerFbGroupPost getPartnerFGPByFGPId(Long id);

    List<PartnerFbGroupPost> createList(List<PartnerFbGroupPost> listNewPartnerFGP);

    List<PartnerFbGroupPost> findDuringDate(Date fromDate, Date toDate);

    PartnerFbGroupPost getPartnerFGPByCandidateJobId(Long candidateJobId);

    List<Object[]> getPagePartner(Date fromDate, Date toDate, Long id);
}
