package vn.yotel.jobsearch247.cms.scheduled;

import jnr.ffi.annotations.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.jpa.PartnerFbGroupPost;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.service.PartnerFGPService;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class DivisionFbGroupPostPartnerScheduled {

    @Resource
    private FbGroupPostService fbGroupPostService;

    @Resource
    private PartnerFGPService partnerFGPService;


    @Scheduled(cron = "0 00 05 * * ?")
    public void divisionWorkPartnerScheduled() {
        Date fromDate;
        Date toDate;
        Calendar calendar = Calendar.getInstance();
        toDate = calendar.getTime();
        calendar.add(Calendar.DATE, 0);
        calendar.set(Calendar.HOUR, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        fromDate = calendar.getTime();
        //list các câu hỏi chưa được giao cho cộng tác viên và bài post hệ thống k thể xử lý.
        List<BigInteger> listFbGroupPostId = fbGroupPostService.getListFbGroupPostIdDivisionToPartner(FbGroupPost.statusDivisionPartner.NOT_DIVISION.getValue());
        List<BaseChoice> baseChoiceList = partnerFGPService.getListUserRoleForChoices((long) 3);

        int constQuery = 200;
        int countUser = baseChoiceList.size();
        int countQuery = listFbGroupPostId.size();
        List<PartnerFbGroupPost> partnerFbGroupPostList = partnerFGPService.findDuringDate(fromDate, toDate);

        int countPartnerFbGroupPost = partnerFbGroupPostList.size();
        List<PartnerFbGroupPost> listNewPartnerFGP = new ArrayList<PartnerFbGroupPost>();

        if (!listFbGroupPostId.isEmpty() && countPartnerFbGroupPost < 2 * countUser * constQuery) {
            for (int i = 0; i < countQuery; i++) {
                for (int j = 0; j < countUser; j++) {
                    if (!listFbGroupPostId.get(i).equals(null)) {
                        PartnerFbGroupPost partnerFbGroupPost = new PartnerFbGroupPost();
                        partnerFbGroupPost.setAdminId((long) 1);
                        partnerFbGroupPost.setPartnerId(Long.valueOf(baseChoiceList.get(j).getValue()));
                        partnerFbGroupPost.setStatus(0);
                        partnerFbGroupPost.setFbGroupPostId(Long.valueOf(String.valueOf(listFbGroupPostId.get(i))));
                        partnerFbGroupPost.setCandidateJobId(Long.valueOf(0));
                        partnerFbGroupPost.setCreatedTime(toDate);
                        partnerFbGroupPost.setType(1);
                        listNewPartnerFGP.add(partnerFbGroupPost);
                        // cập nhập trạng thái division của bài đăng.
                        FbGroupPost fbGroupPost = fbGroupPostService.getById(listFbGroupPostId.get(i));
                        fbGroupPost.setStatusDivisionPartner(FbGroupPost.statusDivisionPartner.DIVISION.getValue());
                        fbGroupPost.setStatusDataProcessOfPartner(FbGroupPost.statusDataProcessOfPartner.PARTNER_NOT_CHECK.getValue());
                        fbGroupPost.setStatusSystemCheckPartner(null);
                        fbGroupPostService.update(fbGroupPost);
                        i++;
                    }
                }
                i--;
                if (countPartnerFbGroupPost + i >= 2 * constQuery * countUser - 1) break;
            }

        }
        if (listNewPartnerFGP.size() != 0) {
            partnerFGPService.createList(listNewPartnerFGP);
        }
    }
}
