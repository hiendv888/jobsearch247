package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.Keyword;

import java.util.List;

public interface KeywordService extends GenericBo<Keyword, Long> {
    List<Keyword> getAllKeywordCandidateActive();
}
