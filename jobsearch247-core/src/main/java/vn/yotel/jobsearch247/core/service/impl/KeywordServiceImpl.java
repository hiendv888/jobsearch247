package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.Keyword;
import vn.yotel.jobsearch247.core.repository.KeywordRepo;
import vn.yotel.jobsearch247.core.service.KeywordService;

import javax.annotation.Resource;
import java.util.List;

@Service(value = "keywordService")
public class KeywordServiceImpl extends GenericBoImpl<Keyword, Long> implements KeywordService {
    @Resource KeywordRepo keywordRepo;

    public KeywordRepo getDAO() {
        return keywordRepo;
    }

    @Override
    public List<Keyword> getAllKeywordCandidateActive() {
        return keywordRepo.getAllByGroupAndStatus(Keyword.Group.CANDIDATE, 1);
    }
}
