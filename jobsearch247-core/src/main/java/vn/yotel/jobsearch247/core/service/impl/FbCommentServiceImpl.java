package vn.yotel.jobsearch247.core.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.FbComment;
import vn.yotel.jobsearch247.core.repository.FbCommentRepo;
import vn.yotel.jobsearch247.core.service.FbCommentService;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service(value = "fbCommentService")
public class FbCommentServiceImpl extends GenericBoImpl<FbComment, Long> implements FbCommentService {
    Logger logger = LoggerFactory.getLogger(FbCommentServiceImpl.class);

    @Resource
    private FbCommentRepo fbCommentRepo;

    @Override
    public FbCommentRepo getDAO() {
        return fbCommentRepo;
    }


    @Override
    public void saveAll(List<FbComment> list) {
        fbCommentRepo.save(list);
    }

    @Override
    public FbComment findOneCmtLv1ByCommentId(String commentId) {
        return fbCommentRepo.findOneCmtLv1ByCommentId(commentId);
    }

    @Override
    public FbComment findByReplyCommentId(String replyCmtId) {
        return fbCommentRepo.findByReplyCommentId(replyCmtId);
    }

    @Override
    public List<FbComment> getListByIdFrame(Long id1, Long id2) {
        return fbCommentRepo.getListByIdFrame(id1, id2);
    }

    @Override
    public FbComment getOneForTestConvertDate() {
        return fbCommentRepo.getOneForTestConvertDate();
    }

    @Override
    public FbComment getOneForConvertDate(Long fromId) {
        return fbCommentRepo.getOneForConvertDate(fromId);
    }

    @Override
    public Integer getAmountPostByUidAndFromTimeCmt(String uid, Date fromTime) {
        return fbCommentRepo.getAmountPostByUidAndFromTimeCmt(uid, fromTime);
    }


}
