package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.yotel.jobsearch247.core.jpa.PartnerFbGroupPost;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

public interface PartnerFGPRepo extends JpaRepository<PartnerFbGroupPost, Long> {

    @Query(
            value = "select " +
                    "  p.id, p.admin_id, a.user_name admin_name, p.partner_id, u.user_name partner_name, p.fb_group_post_id, " +
                    " p.candidate_job_id, p.type, p.status, p.created_date, f.fb_post_id " +
                    " from partner_fb_group_post p" +
                    " left join auth_user a on p.admin_id = a.id " +
                    " left join auth_user u on p.partner_id = u.id " +
                    " left join fb_group_post f on f.id = p.fb_group_post_id" +
                    " where p.created_date between  :fromDate and :toDate and ( :par_id is null or p.partner_id = :par_id) " +
                    " and ( :status is null or p.status = :status) " +
                    " and ( :fbPostId is null or f.fb_post_id = :fbPostId ) " +
                    " order by p.created_date desc \n-- #pageable\n",
            countQuery = " select count(*) from partner_fb_group_post p" +
                    " left join fb_group_post f on f.id = p.fb_group_post_id " +
                    " where p.created_date between  :fromDate and :toDate and ( :par_id is null or p.partner_id = :par_id) " +
                    " and ( :fbPostId is null or f.fb_post_id = :fbPostId ) " +
                    " and ( :status is null or p.status = :status ) ",
            nativeQuery = true)
    Page<Object[]> getPagePartnerFGP(@Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("par_id") Long par_id,
                                     @Param("fbPostId") Long fbPostId, @Param("status") Integer status, Pageable pageable);

    @Query(value = "SELECT u.id, u.user_name " +
            "FROM auth_user_role a " +
            "left join auth_user u on a.user_id = u.id " +
            "where a.role_id = :role", nativeQuery = true)
    List<Object[]> getListUserRoleForChoices(@Param("role") Long role);

    @Query( value = "select * from partner_fb_group_post p where p.fb_group_post_id = :id", nativeQuery = true)
    PartnerFbGroupPost getPartnerFGPByFGPId(@Param("id") Long id);

    @Query( value = "select * from partner_fb_group_post p where p.created_date between :fromDate and :toDate", nativeQuery = true)
    List<PartnerFbGroupPost> findDuringDate(@Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query( value = "select * from partner_fb_group_post p where p.candidate_job_id = :id", nativeQuery = true)
    PartnerFbGroupPost getPartnerFGPByCandidateJobId(@Param("id") Long candidateJobId);

    @Query ( value = "SELECT p.partner_id, u.user_name," +
            "   SUM(CASE p.status WHEN 1 THEN 1 ELSE 0 END), " +
            "   SUM(CASE p.status WHEN 0 THEN 1 ELSE 0 END), " +
            "   SUM(CASE p.status WHEN 2 THEN 1 ELSE 0 END) " +
            " FROM partner_fb_group_post p" +
            " JOIN auth_user u on p.partner_id = u.id" +
            " WHERE ( p.partner_id = :par_id or :par_id is null)" +
            "   AND p.created_date between :fromDate and :toDate " +
            " GROUP BY p.partner_id ",
            nativeQuery = true)
    List<Object[]> getPagePartner(@Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("par_id") Long id);
}
