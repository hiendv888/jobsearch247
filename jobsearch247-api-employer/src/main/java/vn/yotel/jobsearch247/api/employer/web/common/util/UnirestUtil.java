package vn.yotel.jobsearch247.api.employer.web.common.util;

import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.request.HttpRequestWithBody;

public class UnirestUtil {
    public static HttpRequestWithBody postJson(String url) {
        return Unirest.post(url).header("content-type", "application/json");
    }
}
