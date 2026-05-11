//package vn.yotel.jobsearch247.cms.scheduled;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//import vn.yotel.jobsearch247.core.jpa.CandidateJob;
//import vn.yotel.jobsearch247.core.jpa.PartnerFbGroupPost;
//import vn.yotel.jobsearch247.core.model.BaseChoice;
//import vn.yotel.jobsearch247.core.service.CandidateJobService;
//import vn.yotel.jobsearch247.core.service.PartnerFGPService;
//
//import javax.annotation.Resource;
//import java.math.BigInteger;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.List;
//
//@Component
//@Slf4j
//public class DivisionCandidateJobPartnerScheduled {
//    @Resource
//    private CandidateJobService candidateJobService;
//
//    @Resource
//    private PartnerFGPService partnerFGPService;
//
//    @Scheduled(cron = "0 00 05 * * ?")
//    public void divisionWorkCandidateJob() {
//        Date fromDate;
//        Date toDate;
//        Calendar calendar = Calendar.getInstance();
//        toDate = calendar.getTime();
//        calendar.set(Calendar.HOUR, 0);
//        calendar.set(Calendar.MINUTE, 0);
//        calendar.set(Calendar.SECOND, 0);
//        fromDate = calendar.getTime();
//        //list các câu hỏi chưa được giao cho cộng tác viên
//        List<BigInteger> listCandidateJob = candidateJobService.getListCandidateJobByStatusCheck(CandidateJob.statusDivisionPartner.NOT_DIVISION.getValue());
//        List<BaseChoice> baseChoiceList = partnerFGPService.getListUserRoleForChoices((long) 3);
//
//        int constQuery = 500;
//        int countUser = baseChoiceList.size();
//        int countQuery = listCandidateJob.size();
//        List<PartnerFbGroupPost> partnerFbGroupPostList = partnerFGPService.findDuringDate(fromDate, toDate);
//        int countPartnerFbGroupPost = partnerFbGroupPostList.size();
//
//        List<PartnerFbGroupPost> listNewPartnerFGP = new ArrayList<PartnerFbGroupPost>();
//
//        if (!listCandidateJob.isEmpty() && countPartnerFbGroupPost < countUser * constQuery) {
//            for (int i = 0; i < countQuery; i++) {
//                for (int j = 0; j < countUser; j++) {
//                    if (!listCandidateJob.get(i).equals(null)) {
//                        PartnerFbGroupPost partnerFbGroupPost = new PartnerFbGroupPost();
//                        partnerFbGroupPost.setAdminId((long) 1);
//                        partnerFbGroupPost.setPartnerId(Long.valueOf(baseChoiceList.get(j).getValue()));
//                        partnerFbGroupPost.setStatus(0);
//                        partnerFbGroupPost.setFbGroupPostId(Long.valueOf(0));
//                        partnerFbGroupPost.setCandidateJobId(Long.valueOf(String.valueOf(listCandidateJob.get(i))));
//                        partnerFbGroupPost.setCreatedTime(toDate);
//                        partnerFbGroupPost.setType(2);
//                        listNewPartnerFGP.add(partnerFbGroupPost);
//                        // cập nhập trạng thái division của candidateJob
//                        CandidateJob candidateJob = candidateJobService.getById(listCandidateJob.get(i));
//                        candidateJob.setStatusDivisionPartner(CandidateJob.statusDivisionPartner.DIVISION.getValue());
//                        candidateJob.setStatusSystemCheckPartner(null);
//                        candidateJob.setStatusDataProcessOfPartner(CandidateJob.statusDataProcessOfPartner.PARTNER_NOT_CHECK.getValue());
//                        candidateJobService.update(candidateJob);
//                        i++;
//                    }
//                }
//                i--;
//                if (countPartnerFbGroupPost + i >= constQuery * countUser - 1) break;
//            }
//        }
//        if (listNewPartnerFGP.size() != 0) {
//            partnerFGPService.createList(listNewPartnerFGP);
//        }
//    }
//}
