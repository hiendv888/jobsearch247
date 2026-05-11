package vn.yotel.jobsearch247.api.employer.web.thread;

//import lombok.extern.slf4j.Slf4j;

import vn.yotel.commons.exception.AppException;
import vn.yotel.jobsearch247.api.employer.web.conextFacade.AppContext;
import vn.yotel.jobsearch247.api.employer.web.service.FbCandidateCustomService;
import vn.yotel.thread.ManageableThread;

//@Slf4j
public class ProcessUpdateFbCandidateInfo extends ManageableThread {
    private FbCandidateCustomService fbCandidateCustomService;

    //    @SuppressWarnings("unchecked")
    @Override
    protected void loadParameters() throws AppException {
        this.fbCandidateCustomService = (FbCandidateCustomService) AppContext.getBean("fbCandidateCustomService");

    }

    @Override
    protected boolean processSession() throws AppException {
        while (!requireStop) {
            try {
                boolean isFinished = fbCandidateCustomService.updateCandidateEmptyInfo();
                requireStop = isFinished;
                this.safeSleep(1000);
            } catch (Exception ex) {
//                log.error("", ex);
                ex.printStackTrace();
                requireStop = true;
            }
        }
        return true;
    }
}
