package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.helper.BaseChoiceHelper;
import vn.yotel.jobsearch247.core.jpa.PartnerFbGroupPost;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.repository.PartnerFGPRepo;
import vn.yotel.jobsearch247.core.service.PartnerFGPService;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service(value = "PartnerFGPService")
public class PartnerFGPServiceImpl extends GenericBoImpl<PartnerFbGroupPost, Long> implements PartnerFGPService {

    @Resource
    private PartnerFGPRepo partnerFGPRepo;

    @Override
    public <E extends JpaRepository<PartnerFbGroupPost, Long>> E getDAO() {
        return (E)partnerFGPRepo;
    }

    @Override
    public List<Object[]> getPagePartner(Date fromDate, Date toDate, Long id) {
        return partnerFGPRepo.getPagePartner(fromDate, toDate, id);
    }

    @Override
    public PartnerFbGroupPost getPartnerFGPByCandidateJobId(Long candidateJobId) {
        return partnerFGPRepo.getPartnerFGPByCandidateJobId(candidateJobId);
    }

    @Override
    public Page<Object[]> getPagePartnerFGP(Date fromDate, Date toDate, Long par_id, Long fbPostId, Integer status, Pageable pageable) {
        return partnerFGPRepo.getPagePartnerFGP(fromDate, toDate, par_id, fbPostId, status, pageable);
    }

    @Override
    public List<BaseChoice> getListUserRoleForChoices(Long role) {
        List<Object[]> objects = partnerFGPRepo.getListUserRoleForChoices(role);
        return BaseChoiceHelper.buildList(objects);
    }

    @Override
    public PartnerFbGroupPost getPartnerFGPByFGPId(Long id) {
        return partnerFGPRepo.getPartnerFGPByFGPId(id);
    }

    @Override
    public List<PartnerFbGroupPost> createList(List<PartnerFbGroupPost> listNewPartnerFGP) {
        return partnerFGPRepo.save(listNewPartnerFGP);
    }

    @Override
    public List<PartnerFbGroupPost> findDuringDate(Date fromDate, Date toDate) {
        return partnerFGPRepo.findDuringDate(fromDate, toDate);
    }
}
