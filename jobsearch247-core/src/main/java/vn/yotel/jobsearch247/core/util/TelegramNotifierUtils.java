package vn.yotel.jobsearch247.core.util;


import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.exceptions.UnirestException;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class TelegramNotifierUtils {
    public static Map<String , String> msgSentMap = new HashMap<>();

    public static class Bot01 {
        private static String CHAT_ID = "-417496068";
        private static String TOKEN = "1357275212:AAFsTW7S3EzEWVUfpyzCPVQQQiwyR20mVjM";

        public static boolean sendMessageText(String message) {
            try {
                TelegramNotifierUtils.sendMessageText(CHAT_ID, TOKEN, message);
            } catch (Throwable t) {
                log.error("{}", t);
                return false;
            }
            return true;
        }
    }

    public static class Bot02 {
        private static String CHAT_ID = "-450493202";
        private static String TOKEN = "1357275212:AAFsTW7S3EzEWVUfpyzCPVQQQiwyR20mVjM";

        public static boolean sendMessageText(String message) {
            try {
                TelegramNotifierUtils.sendMessageText(CHAT_ID, TOKEN, message);
            } catch (Throwable t) {
                log.error("{}", t);
                return false;
            }
            return true;
        }
    }

    private static void sendMessageText(String chatId, String token, String message) throws UnirestException {

        String url = "https://api.telegram.org/bot" + token + "/sendMessage";
        HttpResponse<String> httpResponse = Unirest.get(url)
                                                    .queryString("chat_id", chatId)
                                                    .queryString("text", message)
                                                    .queryString("parse_mode", "html")
                                                    .asString();
    }
}
