package vn.yotel.jobsearch247.cms.scheduled;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.model.OrderGetInfoModel;

import javax.annotation.Resource;
import java.util.Queue;

@Component
@Slf4j
public class ScanInfoFbGroupDailyScheduled {

    @Resource
    Queue<OrderGetInfoModel> orderGetInfoQueue;

    @Scheduled(cron = "0 1 0 * * ?")
    public void scanInfoFbGroupDaily() {
        System.out.println("scanInfoFbGroupDaily");
       OrderGetInfoModel orderModel = new OrderGetInfoModel();
       orderModel.setType(Constants.TypeGetInfo.GET_INFO_GROUP_DAILY);
       orderModel.setObject("Scan info daily");
       orderGetInfoQueue.offer(orderModel);
    }
}
