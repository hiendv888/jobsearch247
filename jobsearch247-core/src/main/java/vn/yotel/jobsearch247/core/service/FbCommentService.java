package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.FbComment;

import java.util.Date;
import java.util.List;

public interface FbCommentService extends GenericBo<FbComment, Long> {
    void saveAll(List<FbComment> list);

    FbComment findOneCmtLv1ByCommentId(String commentId);

    FbComment findByReplyCommentId(String replyCmtId);

    List<FbComment> getListByIdFrame(Long id1, Long id2);

    FbComment getOneForTestConvertDate();

    FbComment getOneForConvertDate(Long fromId);

    Integer getAmountPostByUidAndFromTimeCmt(String uid, Date fromTime);
}
