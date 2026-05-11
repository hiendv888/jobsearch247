package vn.yotel.jobsearch247.core.service;

import vn.yotel.jobsearch247.core.jpa.FbComment;

public interface FilterService {
	void filterRecruiterAndCandidate(String fbUId, String fbUName, String content);
	void filterRecruiterAndCandidate(String fbUId, String fbUName, String content, Long jobId, Integer locationId, Integer foundFrom, Long idFbComment);
	boolean checkIsContentOfRecruiter(String content);

	boolean checkCmtIsRecruit(FbComment fbComment);
}
