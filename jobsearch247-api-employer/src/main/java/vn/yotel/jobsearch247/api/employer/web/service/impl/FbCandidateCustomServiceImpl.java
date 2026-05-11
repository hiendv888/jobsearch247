package vn.yotel.jobsearch247.api.employer.web.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.jobsearch247.api.employer.web.service.FbCandidateCustomService;
import vn.yotel.jobsearch247.core.helper.FbCandidateHelper;
import vn.yotel.jobsearch247.core.jpa.FbCandidate;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.transaction.Transactional;
import java.util.List;

@Service(value = "fbCandidateCustomService")
public class FbCandidateCustomServiceImpl implements FbCandidateCustomService {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public boolean updateCandidateEmptyInfo() throws Exception {
        try {
            Query query = entityManager.createQuery("SELECT f from FbCandidate f where f.info is null", FbCandidate.class);
            query.setMaxResults(20);
            List<FbCandidate> fbCandidateList = query.getResultList();
            for (FbCandidate fbCandidate : fbCandidateList) {
                FbCandidateHelper.updateInfo(fbCandidate);
            }
            if(fbCandidateList.size() == 0) {
                return true;
            }
            return false;
        } catch (Exception ex) {
            throw ex;
        }
    }
}
