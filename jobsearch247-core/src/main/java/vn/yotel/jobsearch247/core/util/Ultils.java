package vn.yotel.jobsearch247.core.util;

import org.apache.commons.lang3.RandomStringUtils;

import javax.xml.bind.DatatypeConverter;

import java.io.File;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Ultils {

    public static SimpleDateFormat sdf_yyyyMMddHHmmssSSS = new SimpleDateFormat("yyyyMMddHHmmssSSS");
    public static SimpleDateFormat sdf_yyMMddHHmmss = new SimpleDateFormat("yyMMddHHmmss");
    public static SimpleDateFormat sdfddMMyyyyHHmmss = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    private static Random RANDOM = new Random();
    public static NumberFormat formatter = new DecimalFormat("#,##0");

    /**
     * Lấy đinh dạng chuẩn cho số diện thoại - Việt nam
     *
     * @param msisdn
     * @return
     */
    public static String getFormattedMsisdn(final String msisdn) {
        if (msisdn == null || msisdn.isEmpty()) {
            return null;
        }
        String msisdnFormatted = msisdn;
        if (msisdn.startsWith("+84")) {
            msisdnFormatted = msisdn.substring(3);
        } else if (msisdn.startsWith("84")) {
            msisdnFormatted = msisdn.substring(2);
        } else if (msisdn.startsWith("0")) {
            msisdnFormatted = msisdn.substring(1);
        }
        return msisdnFormatted;
    }

    public static byte[] fromHex(String hex) {
        hex = hex.trim();
        byte[] binary = new byte[hex.length() / 2];
        for (int i = 0; i < binary.length; ++i) {
            binary[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return binary;
    }

    public static boolean isHex(String cadena) {
        if (cadena.length() == 0 ||
                (cadena.charAt(0) != '-' && Character.digit(cadena.charAt(0), 16) == -1))
            return false;
        if (cadena.length() == 1 && cadena.charAt(0) == '-')
            return false;

        for (int i = 1; i < cadena.length(); i++)
            if (Character.digit(cadena.charAt(i), 16) == -1)
                return false;
        return true;
    }

    public static String convertStringToDate(String str, int number) {
        String response = "";
        response = str.trim();
        response = response.substring(0, number);
        return response;
    }

    public static boolean checkNumber(String s) throws Exception {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) {

            } else return false;
        }
        return true;
    }

    /**
     * Kiểm tra số điện thoại
     *
     * @param numberPhone
     * @return
     */
    public static boolean checkNumberPhone(String numberPhone) {
        Pattern pattern = Pattern.compile("^[0-9]*$");
        Matcher matcher = pattern.matcher(numberPhone);
        if (!matcher.matches()) {
            return false;
        }
        if (numberPhone.length() == 10 || numberPhone.length() == 11) {
            switch (numberPhone.length()) {
                case 10:
                    if (!numberPhone.substring(0, 1).equals("0")) {
                        return false;
                    }
                    break;
                case 11:
                    if (!numberPhone.substring(0, 2).equals("84")) {
                        return false;
                    }
                    break;
            }
        } else {
            return false;
        }
        return true;
//        if (numberPhone.length() == 10 || numberPhone.length() == 11) {
//            if (numberPhone.length() == 10) {
//                if (!numberPhone.substring(0, 1).equals("0")) {
//                    return false;
//                }
//            } else if (numberPhone.length() == 11) {
//                if (!numberPhone.substring(0, 2).equals("84")) {
//                    return false;
//                }
//            }
//        } else {
//            return false;
//        }
//        return true; // mặc định là số đúng
    }

    public static String generateTransId() {
        String val1 = sdf_yyyyMMddHHmmssSSS.format(new Date());
        String val2 = String.format("%03d", RANDOM.nextInt(999));
        return val1 + val2;
    }

    public static String generateContentRandom() {
        String val1 = RandomStringUtils.randomAlphanumeric(12);
        String val2 = String.format("%03d", RANDOM.nextInt(999));
        return val1 + val2;
    }

    private static final char[] SOURCE_CHARACTERS = {'À', 'Á', 'Â', 'Ã', 'È', 'É',
            'Ê', 'Ì', 'Í', 'Ò', 'Ó', 'Ô', 'Õ', 'Ù', 'Ú', 'Ý', 'à', 'á', 'â',
            'ã', 'è', 'é', 'ê', 'ì', 'í', 'ò', 'ó', 'ô', 'õ', 'ù', 'ú', 'ý',
            'Ă', 'ă', 'Đ', 'đ', 'Ĩ', 'ĩ', 'Ũ', 'ũ', 'Ơ', 'ơ', 'Ư', 'ư', 'Ạ',
            'ạ', 'Ả', 'ả', 'Ấ', 'ấ', 'Ầ', 'ầ', 'Ẩ', 'ẩ', 'Ẫ', 'ẫ', 'Ậ', 'ậ',
            'Ắ', 'ắ', 'Ằ', 'ằ', 'Ẳ', 'ẳ', 'Ẵ', 'ẵ', 'Ặ', 'ặ', 'Ẹ', 'ẹ', 'Ẻ',
            'ẻ', 'Ẽ', 'ẽ', 'Ế', 'ế', 'Ề', 'ề', 'Ể', 'ể', 'Ễ', 'ễ', 'Ệ', 'ệ',
            'Ỉ', 'ỉ', 'Ị', 'ị', 'Ọ', 'ọ', 'Ỏ', 'ỏ', 'Ố', 'ố', 'Ồ', 'ồ', 'Ổ',
            'ổ', 'Ỗ', 'ỗ', 'Ộ', 'ộ', 'Ớ', 'ớ', 'Ờ', 'ờ', 'Ở', 'ở', 'Ỡ', 'ỡ',
            'Ợ', 'ợ', 'Ụ', 'ụ', 'Ủ', 'ủ', 'Ứ', 'ứ', 'Ừ', 'ừ', 'Ử', 'ử', 'Ữ',
            'ữ', 'Ự', 'ự',};

    private static final char[] DESTINATION_CHARACTERS = {'A', 'A', 'A', 'A', 'E',
            'E', 'E', 'I', 'I', 'O', 'O', 'O', 'O', 'U', 'U', 'Y', 'a', 'a',
            'a', 'a', 'e', 'e', 'e', 'i', 'i', 'o', 'o', 'o', 'o', 'u', 'u',
            'y', 'A', 'a', 'D', 'd', 'I', 'i', 'U', 'u', 'O', 'o', 'U', 'u',
            'A', 'a', 'A', 'a', 'A', 'a', 'A', 'a', 'A', 'a', 'A', 'a', 'A',
            'a', 'A', 'a', 'A', 'a', 'A', 'a', 'A', 'a', 'A', 'a', 'E', 'e',
            'E', 'e', 'E', 'e', 'E', 'e', 'E', 'e', 'E', 'e', 'E', 'e', 'E',
            'e', 'I', 'i', 'I', 'i', 'O', 'o', 'O', 'o', 'O', 'o', 'O', 'o',
            'O', 'o', 'O', 'o', 'O', 'o', 'O', 'o', 'O', 'o', 'O', 'o', 'O',
            'o', 'O', 'o', 'U', 'u', 'U', 'u', 'U', 'u', 'U', 'u', 'U', 'u',
            'U', 'u', 'U', 'u',};

    private static final char[] SOURCE_CHARACTERS_SPECIAL = {'(', ',', ')', '^', '&', '#', '*', '/', };
    
    public static char removeAccent(char ch) {
        int index = Arrays.binarySearch(SOURCE_CHARACTERS, ch);
        if (index >= 0) {
            ch = DESTINATION_CHARACTERS[index];
        }
        return ch;
    }

    public static String removeAccent(String str) {
    	StringBuilder sb = new StringBuilder(str);
    	for (int i = 0; i < sb.length(); i++) {
    		sb.setCharAt(i, removeAccent(sb.charAt(i)));
    	}
    	return sb.toString();
    }
    
    public static String removeSpecialCharacter(String str) {
        StringBuilder sb = new StringBuilder(str);
        for (int i = 0; i < sb.length(); i++) {
            sb.setCharAt(i, removeAccent(sb.charAt(i)));
        }
        return sb.toString();
    }

    /**
     * author hungtv
     * convert từ định dạng số ddienj thoại sang định dạng pdu
     *
     * @param mobile
     * @return
     */
    public static String convertStringMobile(String mobile) {
        String result = "";
        if (mobile.length() == 10) {
            int numberCheck = 0;
            int startIndex = 0;
            int nextIndex = 2;
            String mobileDefault = mobile;
            System.out.println(mobileDefault.length() / 2);
            while (numberCheck != (mobileDefault.length() / 2)) {
                String tempTwoCharacter = mobile.substring(startIndex, nextIndex);
                StringBuilder temp = new StringBuilder();
                temp.append(tempTwoCharacter);
                temp = temp.reverse();
                result += temp;
                startIndex = nextIndex;
                nextIndex = nextIndex + 2;
                numberCheck++;
            }
        } else if (mobile.length() == 11) {
            mobile += "F";
            int numberCheck = 0;
            int startIndex = 0;
            int nextIndex = 2;
            String mobileDefault = mobile;
            while (numberCheck != (mobileDefault.length() / 2)) {
                String tempTwoCharacter = mobile.substring(startIndex, nextIndex);
                StringBuilder temp = new StringBuilder();
                temp.append(tempTwoCharacter);
                temp = temp.reverse();
                result += temp;
                startIndex = nextIndex;
                nextIndex = nextIndex + 2;
                numberCheck++;
            }
        }
        return result;
    }

    public static String encodeMessageToHex(String message) throws Exception {
        byte[] myBytes = message.getBytes("UTF-16");
        String hexString = DatatypeConverter.printHexBinary(myBytes);
        if (hexString.startsWith("FEFF")) {
            hexString = hexString.substring(4);
        }
        return hexString;
    }


    public synchronized static String replaceContent(String contentReplace, String contentMessage, String regex) {
        String[] p = contentReplace.split(",");
        if (contentMessage.contains(regex)) {
            if (regex.contains("[") || regex.contains("^") || regex.contains("$") ||
                    regex.contains("|") || regex.contains("?") ||
                    regex.contains("*") || regex.contains("+") ||
                    regex.contains("(") || regex.contains(")")) {
                String s = "\\" + regex;
                contentMessage = contentMessage.replaceAll(s + "", p[new Random().nextInt(p.length)] + "");
            } else {
                if (p.length > 1) {
                    contentMessage = contentMessage.replaceAll(regex + "", p[new Random().nextInt(p.length)] + "");
                } else {
                    contentMessage = contentMessage.replaceAll(regex + "", p[0] + "");
                }
            }
        }
        return contentMessage;
    }
    
 // Uses listFiles method  
    public static File[] listAllFiles(File folder){
      File[] fileNames = folder.listFiles();
      for(File file : fileNames){
    	  System.out.println(file);
      }
      return fileNames;
    }
    
}
