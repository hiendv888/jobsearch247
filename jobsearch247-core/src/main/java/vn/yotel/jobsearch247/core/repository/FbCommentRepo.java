package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.FbComment;

import java.util.Date;
import java.util.List;

@Repository(value = "fbCommentRepo")
public interface FbCommentRepo extends JpaRepository<FbComment, Long> {

    @Query(value = "select * from fb_comment c where c.comment_id = :commentId " +
                                                "and (c.reply_comment_id is null or c.reply_comment_id = '')" +
                                                    "limit 1", nativeQuery = true)
    FbComment findOneCmtLv1ByCommentId(@Param("commentId") String commentId);

    FbComment findByReplyCommentId(String replyCommentId);

    @Query(value = "select * from fb_comment c where c.id > :id1 and c.id < :id2", nativeQuery = true)
    List<FbComment> getListByIdFrame(@Param("id1") Long id1, @Param("id2") Long id2);

    @Query (value = "select * from fb_comment where comment_date is null and description is not null order by id desc limit 1", nativeQuery = true)
    FbComment getOneForTestConvertDate();

    @Query (value = "select * from fb_comment where (:fromId is null or id > :fromId) and comment_date is null and description is not null limit 1", nativeQuery = true)
    FbComment getOneForConvertDate(@Param("fromId") Long fromId);

    @Query(value = "select version, count(*) as total from fb_comment where version is not null group by version order by total desc", nativeQuery = true)
    List<Object[]> getForAnalysisTime();

    @Query(value = "SELECT c FROM FbComment c WHERE c.uid = :uid AND c.commentDate > :fromTime")
    List<FbComment> getAllByUidAndFromTimeCmt(@Param("uid") String uid, @Param("fromTime") Date fromTime);

    @Query(value = "SELECT COUNT(c.postId) FROM FbComment c WHERE c.uid = :uid AND c.commentDate > :fromTime")
    Integer getAmountPostByUidAndFromTimeCmt(@Param("uid") String uid, @Param("fromTime") Date fromTime);
}
