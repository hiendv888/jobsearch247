package vn.yotel.jobsearch247.core.util;

import jnr.ffi.annotations.In;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class DateTimeUtils {

//    static SimpleDateFormat sdf2 = new SimpleDateFormat("E, MMMM dd, yyyy 'at' h:mm a");
    static SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    static SimpleDateFormat sdf2 = new SimpleDateFormat("MMMM dd 'at' h:mm a");
    static Pattern patterTimeCaseMinute = Pattern.compile("([0-9]{1,2}) phút"); // 41 phút
    static Pattern patternDateCaseHour = Pattern.compile("([0-9]{1,2}) giờ"); // 2 giờ
    static Pattern patternDateCaseYesterday = Pattern.compile("Hôm qua lúc ([0-9]{1,2}):([0-9]{1,2})"); // Hôm qua lúc 07:35
    static Pattern patternDateCaseDayOfWeek = Pattern.compile("vào thứ ([0-9]{1})"); // vào thứ 5 FbCommentId:5264603
    static Pattern patternDateCaseFriday = Pattern.compile("Hôm qua lúc ([0-9]{1,2}):([0-9]{1,2})"); // vào thứ 6 FbCommentId:5264609
    static Pattern patternDateCaseSunday = Pattern.compile("Hôm qua lúc ([0-9]{1,2}):([0-9]{1,2})"); // vào Chủ Nhật FbCommentId:5264629
    static Pattern patternDateCaseSaturday = Pattern.compile("Hôm qua lúc ([0-9]{1,2}):([0-9]{1,2})"); // vào thứ Bảy FbCommentId:5264609
    static Pattern patternDateCaseWeek = Pattern.compile("([0-9]{1,2}) tuần trước"); // 1 tuần trước
    static Pattern patternDateCase_dMHm = Pattern.compile("([0-9]{1,2}) tháng ([0-9]{1,2}) lúc ([0-9]{1,2}):([0-9]{1,2})"); // 8 tháng 11 lúc 14:49
    static Pattern patternDateCase_dMyHm = Pattern.compile("([0-9]{1,2}) tháng ([0-9]{1,2}), ([0-9]{4}) lúc ([0-9]{1,2}):([0-9]{1,2})"); // 24 tháng 6, 2019 lúc 14:20
    static Pattern patternDateTitle1 = Pattern.compile("([0-9]{1,2}) min");
    static Pattern patternDateTitle2_1 = Pattern.compile("([0-9]{1,2}) hour"); // vd: 8 hours ago
    static Pattern patternDateTitle2 = Pattern.compile("([0-9]{1,2}) hr");
    static Pattern patternDateTitle3 = Pattern.compile("Yesterday at ([0-9]{1,2}):([0-9]{1,2}) ([AMP]{2})");

    static List<DayOfWeek> listDayOfWeek = new ArrayList<>();

    public static Date getDateFromTitle(String title, Date detectTitleTime) {
        if (title.equals("Vừa xong")) {
            return new Date();
        }

        // 41 phút
        Matcher matcher = patterTimeCaseMinute.matcher(title);
        if (matcher.find()) {
            Integer amountMinusMinutes = Integer.valueOf(matcher.group(1))+1 ;
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusMinutes(amountMinusMinutes);
            return dateTime.toDate();
        }

        // 2 giờ
        matcher = patternDateCaseHour.matcher(title);
        if (matcher.find()) {
            Integer amountMinusHour = Integer.valueOf(matcher.group(1))+1;
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusHours(amountMinusHour);
            return dateTime.toDate();
        }

        // Hôm qua lúc 07:35
        matcher = patternDateCaseYesterday.matcher(title);
        if (matcher.find()) {
            Integer hour = Integer.valueOf(matcher.group(1));
            Integer minute = Integer.valueOf(matcher.group(2));
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusDays(1);
            dateTime = dateTime.withTime(hour, minute, 0, 0);
            return dateTime.toDate();
        }

        // vào thứ 2
        Pattern pattern = Pattern.compile("vào thứ ([0-9]{1})");
        matcher = pattern.matcher(title);
        if (matcher.find()) {
            Integer dayOfWeek = Integer.valueOf(matcher.group(1))-1;
            Integer distanceDay = getDistanceDay((new DateTime(detectTitleTime)).getDayOfWeek(), dayOfWeek);
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusDays(distanceDay);
            return dateTime.toDate();
        }

        // vào Chủ Nhật
        if (title.equals("vào Chủ Nhật")) {
            Integer distanceDay = getDistanceDay((new DateTime(detectTitleTime)).getDayOfWeek(), 7);
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusDays(distanceDay);
            return dateTime.toDate();
        }

        // vào thứ Hai
        pattern = Pattern.compile("vào thứ ([\\S]{2,3})");
        matcher = pattern.matcher(title);
        if (matcher.find()) {
            String strDayOfWeek = matcher.group(1);
            Integer dayOfWeek = getDayOfWeekByString(strDayOfWeek);

            Integer distanceDay = getDistanceDay((new DateTime(detectTitleTime)).getDayOfWeek(), dayOfWeek);
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusDays(distanceDay);
            return dateTime.toDate();
        }

        // 1 tuần trước
//        matcher = patternDateCaseWeek.matcher(title);
        pattern = Pattern.compile("([0-9]{1,2}) tuần trước");
        matcher = pattern.matcher(title);
        if (matcher.find()) {
            Integer weekDistance = Integer.valueOf(matcher.group(1));
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusWeeks(weekDistance);
            return dateTime.toDate();
        }

        // thứ Hai tuần trước
        pattern = Pattern.compile("thứ ([\\S]{1,3}) tuần trước");
        matcher = pattern.matcher(title);
        if (matcher.find()) {
            String strDayOfWeek = matcher.group(1);
            Integer dayOfWeek = getDayOfWeekByString(strDayOfWeek);
            Integer dayOfWeek_timeDetectTitle = (new DateTime(detectTitleTime)).getDayOfWeek();
            DateTime dateTime = new DateTime(detectTitleTime);
            if (dayOfWeek_timeDetectTitle >= dayOfWeek) {
                dateTime = dateTime.minusWeeks(1);
            }
            Integer distanceDay = getDistanceDay(dayOfWeek_timeDetectTitle, dayOfWeek);
            dateTime = dateTime.minusDays(distanceDay);
            return dateTime.toDate();
        }

        // Chủ Nhật tuần trước
        if (title.equals("Chủ Nhật tuần trước")) {
            Integer dayOfWeek = 7;
            Integer dayOfWeek_timeDetectTitle = (new DateTime(detectTitleTime)).getDayOfWeek();
            DateTime dateTime = new DateTime(detectTitleTime);
            if (dayOfWeek_timeDetectTitle >= dayOfWeek) {
                dateTime = dateTime.minusWeeks(1);
            }
            Integer distanceDay = getDistanceDay(dayOfWeek_timeDetectTitle, dayOfWeek);
            dateTime = dateTime.minusDays(distanceDay);
            return dateTime.toDate();
        }

        // 8 tháng 11 lúc 14:49
        matcher = patternDateCase_dMHm.matcher(title);
        if (matcher.find()) {
            Integer day = Integer.valueOf(matcher.group(1));
            Integer month = Integer.valueOf(matcher.group(2));
            Integer hour = Integer.valueOf(matcher.group(3));
            Integer minute = Integer.valueOf(matcher.group(4));
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.withDate(dateTime.getYear(), month, day);
            dateTime = dateTime.withTime(hour, minute, 0, 0);
            return dateTime.toDate();
        }

        // 3 tháng trước
        pattern = Pattern.compile("([0-9]{1,2}) tháng trước");
        matcher = pattern.matcher(title);
        if(matcher.find()) {
            Integer monthPrev = Integer.valueOf(matcher.group(1));
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusMonths(monthPrev);
            return dateTime.toDate();
        }

        // 1 năm trước
        pattern = Pattern.compile("([0-9]{1,2}) năm trước");
        matcher = pattern.matcher(title);
        if(matcher.find()) {
            Integer yearPrev = Integer.valueOf(matcher.group(1));
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusYears(yearPrev);
            return dateTime.toDate();
        }

        // 24 tháng 6, 2019 lúc 14:20
//        matcher = patternDateCase_dMyHm.matcher(title);
        pattern = Pattern.compile("([0-9]{1,2}) tháng ([0-9]{1,2}), ([0-9]{4}) lúc ([0-9]{1,2}):([0-9]{1,2})");
        matcher = pattern.matcher(title);
        if (matcher.find()) {
            Integer day = Integer.valueOf(matcher.group(1));
            Integer month = Integer.valueOf(matcher.group(2));
            Integer year = Integer.valueOf(matcher.group(3));
            Integer hour = Integer.valueOf(matcher.group(4));
            Integer minute = Integer.valueOf(matcher.group(5));
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.withDate(year, month, day);
            dateTime = dateTime.withTime(hour, minute, 0, 0);
            return dateTime.toDate();
        }

        matcher = patternDateTitle1.matcher(title);
        if (matcher.find()) {
            Integer amountMinusMinutes = Integer.valueOf(matcher.group(1)) ;
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusMinutes(amountMinusMinutes);
            return dateTime.toDate();
        }

        matcher = patternDateTitle2.matcher(title);
        if (matcher.find()) {
            Integer amountMinusHour = Integer.valueOf(matcher.group(1));
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusHours(amountMinusHour);
            return dateTime.toDate();
        }

        matcher = patternDateTitle2_1.matcher(title);
        if (matcher.find()) {
            Integer amountMinusHour = Integer.valueOf(matcher.group(1));
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusHours(amountMinusHour);
            return dateTime.toDate();
        }

        if (title.equals("Just now")) {
            return new Date();
        }

        matcher = patternDateTitle3.matcher(title);
        if (matcher.find()) {
            Integer hour = Integer.valueOf(matcher.group(1));
            Integer minute = Integer.valueOf(matcher.group(2));
            String APM = matcher.group(3);
            if (APM.equals("PM")) {
                hour += 12;
                if (hour == 24) hour = 12;
            }
            DateTime dateTime = new DateTime(detectTitleTime);
            dateTime = dateTime.minusDays(1);
            try {
                dateTime = dateTime.withTime(hour, minute, 0, 0);
            } catch (Throwable t) {
                log.error("" + t);
                log.debug("title post date: '" + title + "'");
            }

            return dateTime.toDate();
        }

        try {
            Date date = sdf2.parse(title);
            DateTime dateTime = new DateTime(date);
            dateTime = dateTime.withYear((new DateTime()).getYear());
            date = dateTime.toDate();
            log.info("match sdf2, title='{}', date='{}'", title, sdf.format(date));
            return date;
        } catch (Exception e) {
            log.error("date title cannot convert!");
            log.debug("date title : '" + title + "'");
//            TelegramNotifierUtils.Bot01.sendMessageText("date title cannot convert! "+"date title : '" + title + "'");
        }

        return null;
    }

    public static Date getDateFromTitle1(String timeTitle) {
        // Thursday, 9 July 2020 at 03:50
        Pattern pattern = Pattern.compile(", ([0-9]{1,2}) ([a-zA-Z]{1,7}) ([0-9]{4}) at ([0-9]{1,2}):([0-9]{1,2})");
        Matcher matcher = pattern.matcher(timeTitle);
        if (matcher.find()) {
            Map<String, Integer> map = getMapMonth();
            Integer dateNum = Integer.valueOf(matcher.group(1));
            String strMonth = matcher.group(2);
            Integer monthNum = map.get(strMonth);
            Integer yearNum = Integer.valueOf(matcher.group(3));
            Integer hourNum = Integer.valueOf(matcher.group(4));
            Integer minuteNum = Integer.valueOf(matcher.group(5));
            DateTime dateTime = new DateTime(yearNum, monthNum, dateNum, hourNum, minuteNum);
            return dateTime.toDate();
        }

        return null;
    }

    private static Map getMapMonth() {
        Map<String, Integer> map = new HashMap<>();
        map.put("January", 1);
        map.put("February", 2);
        map.put("March", 3);
        map.put("April", 4);
        map.put("May", 5);
        map.put("June", 6);
        map.put("July", 7);
        map.put("August", 8);
        map.put("September", 9);
        map.put("October", 10);
        map.put("November", 11);
        map.put("December", 12);
        return map;
    }

    static Integer getDayOfWeekByString(String strDayOfWeek) {
        switch (strDayOfWeek) {
            case "Hai": return 1;
            case "Ba" : return 2;
            case "Tư" : return 3;
            case "Năm": return 4;
            case "Sáu": return 5;
            case "Bảy": return 6;
        }
        return 0;
    }

    static void initDayOfWeek() {
        DayOfWeek monday = new DayOfWeek(1, null);
        listDayOfWeek.add(monday);

        DayOfWeek tuesday = new DayOfWeek(2, monday);
        listDayOfWeek.add(tuesday);

        DayOfWeek wesneday = new DayOfWeek(3, tuesday);
        listDayOfWeek.add(wesneday);

        DayOfWeek thursday = new DayOfWeek(4, wesneday);
        listDayOfWeek.add(thursday);

        DayOfWeek friday = new DayOfWeek(5, thursday);
        listDayOfWeek.add(friday);

        DayOfWeek saturday = new DayOfWeek(6, friday);
        listDayOfWeek.add(saturday);

        DayOfWeek sunday = new DayOfWeek(7, saturday);
        listDayOfWeek.add(sunday);

        monday.setPrevDay(sunday);
    }

    static Integer getDistanceDay(Integer dayOfWeekHead, Integer dayOfWeekPrevTo) {
        if (listDayOfWeek.size() == 0) {
            initDayOfWeek();
        }
        DayOfWeek dayOfWeek = null;
        for (DayOfWeek d : listDayOfWeek) {
            if (d.getDayOfWeek() == dayOfWeekHead) {
                dayOfWeek = d;
            }
        }
        Integer distanceDay = 0;
        while (dayOfWeekPrevTo >0
                && dayOfWeekPrevTo < 8
                && dayOfWeek != null
                && dayOfWeek.getDayOfWeek() != dayOfWeekPrevTo) {
            distanceDay++;
            dayOfWeek = dayOfWeek.getPrevDay();
        }
        return distanceDay;
    }

    @Data
    static
    class DayOfWeek {
        private Integer dayOfWeek;
        private DayOfWeek prevDay;
        public DayOfWeek(Integer dayOfWeek, DayOfWeek prevDay) {
            this.dayOfWeek = dayOfWeek;
            this.prevDay = prevDay;
        }
    }
}
