package vn.yotel.jobsearch247.cms.util;

import org.jsoup.Connection;
import org.jsoup.Jsoup;

import java.util.Map;
import java.util.stream.Collectors;

public class JsoupUtil {
    private static final int TIME_OUT = 300000;

    private static Connection setDefault(Connection connection) {
        return connection.timeout(TIME_OUT).header("accept", "application/json").ignoreContentType(true);
    }

    private static Connection connect(String url) {
        return setDefault(Jsoup.connect(url));
    }

    public static Connection connect(String url, Map<String, String> params) {
        String paramString = params.entrySet()
                .stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining("&"));
        return connect(url + "?" + paramString);
    }

    public static Connection connect(String url, Map<String, String> params, Connection.Method method) {
        return connect(url, params).method(method);
    }

    public static Connection connect(String url, Connection.Method method) {
        return connect(url).method(method);
    }
}
