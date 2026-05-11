package vn.yotel.jobsearch247.cms.web.controller;

import com.google.common.base.Strings;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.RptSummaryPostDaily;
import vn.yotel.jobsearch247.core.service.RptSummaryPostDailyService;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping(value = "/report")
@Slf4j
public class ReportController {
    @Resource
    private RptSummaryPostDailyService rptSummaryPostDailyService;

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyy");

    @SneakyThrows
    @RequestMapping(value = "/report_scan_posts.html")
    public String reportScanPosts(Model model,
                                  @RequestParam(value = "fromDate", defaultValue = "") String strFromDate,
                                  @RequestParam(value = "toDate", defaultValue = "") String strToDate,
                                  @RequestParam(value = "fbGroupId", defaultValue = "") String fbGroupId,
                                  Pageable pageable
                                  ) {
        Date fromDate = null, toDate = null;
        if (Strings.isNullOrEmpty(strFromDate) || Strings.isNullOrEmpty(strToDate)) {
            DateTime today = (new DateTime());
            fromDate = today.withTimeAtStartOfDay().toDate();
            toDate = today.withTime(23, 59, 59, 999).toDate();
        } else {
            fromDate = sdf.parse(strFromDate);
            fromDate = (new DateTime(fromDate)).withTimeAtStartOfDay().toDate();

            toDate = sdf.parse(strToDate);
            toDate = (new DateTime(toDate)).withTime(23, 59, 59, 999).toDate();
        }
        model.addAttribute("fromDate", sdf.format(fromDate));
        model.addAttribute("toDate", sdf.format(toDate));

        Sort sort = new Sort(new Sort.Order[]{new Sort.Order(Sort.Direction.ASC, "rate")});
        Pageable _pageable = new PageRequest(pageable.getPageNumber(), 100, sort);
//        Pageable _pageable = new PageRequest(pageable.getPageNumber(), Constants.Paging.MAX_SIZE, sort);
        Page<RptSummaryPostDaily> page = rptSummaryPostDailyService.getPageByDateRpt(fromDate, toDate, _pageable);
        model.addAttribute("page", page);
        return "/report/report_scan_posts";
    }
}
