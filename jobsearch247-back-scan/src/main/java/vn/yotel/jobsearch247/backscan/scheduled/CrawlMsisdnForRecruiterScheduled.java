package vn.yotel.jobsearch247.backscan.scheduled;

import com.google.common.base.Strings;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.JsonNode;
import com.mashape.unirest.http.Unirest;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.jpa.FbRecruiter;
import vn.yotel.jobsearch247.core.service.FbRecruiterService;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class CrawlMsisdnForRecruiterScheduled {

    @Resource FbRecruiterService fbRecruiterService;
    Long lastId = null;

    @PostConstruct
    void init () {
        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                FbRecruiter fbRecruiter;
                Long id = null;
                do {
                    fbRecruiter = fbRecruiterService.getOneForCrawlMsisdn(null);
                    if (fbRecruiter != null) {

                        id = fbRecruiter.getId();
                        crawlMsisdn(fbRecruiter);
                    } else {
                        log.debug("stop crawl msisdn, id: {}", id);
                    }
                } while (fbRecruiter != null);
            }
        });
        t1.start();

        Thread t2 = new Thread(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                while (true) {
                    FbRecruiter fbRecruiter = fbRecruiterService.getOneForCrawlMsisdn(lastId);
                    if (fbRecruiter != null) {
                        lastId = fbRecruiter.getId();
                        crawlMsisdn(fbRecruiter);
                    } else {
                        Thread.sleep(60000);
                    }
                }
            }
        });
        t2.start();
    }

    void crawlMsisdn(FbRecruiter fbRecruiter) {
        try {
            String fbUid = fbRecruiter.getFbUId();
            if (!Strings.isNullOrEmpty(fbUid)) {
                String msisdn = getMsisdnByFbUid(fbUid);
                log.debug("id: {}, msisdn: {}", fbRecruiter.getId(), msisdn);
                fbRecruiter.setPhoneNumber(msisdn);
                fbRecruiterService.update(fbRecruiter);
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    public String getMsisdnByFbUid(String fbUid) {
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/x-www-form-urlencoded");
            headers.put("accept", "*/*");
            headers.put("Accept-Encoding", "gzip, deflate, br");
            headers.put("Connection", "keep-alive");
            headers.put("Authorization", "bearer 323f90fa-6626-4f0d-ae8b-2a5da128934c");

            Map<String, Object> fields = new HashMap<>();
            fields.put("fbid", fbUid);

            HttpResponse<JsonNode> jsonResponse
                    = Unirest.post("http://123.30.50.68:8082/v1/customers/msisdn")
                    .headers(headers).fields(fields)
                    .asJson();

            String strJson = jsonResponse.getBody().toString();
            JSONObject jsonObject = new JSONObject(strJson);
            Integer status = (Integer) jsonObject.get("status");
            if (status == 200) {
                String content = jsonObject.get("content").toString();
                if (!Strings.isNullOrEmpty(content)) {
                    JSONObject jsonContent = new JSONObject(content);
                    return jsonContent.get("msisdn").toString();
                }
            } else {
                log.debug("status crawl: {}", status);
                log.debug("response: {}", strJson);
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return "error500";
    }
}
