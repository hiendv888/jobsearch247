//package vn.yotel.jobsearch247.api.employer.web.common.util;
//
//import java.text.SimpleDateFormat;
//import java.util.Date;
//
//public class StringUtil {
//
//	public static String format(Date date, String pattern) {
//		if (date == null)
//			return null;
//		SimpleDateFormat fmt = new SimpleDateFormat(pattern);
//		return fmt.format(date);
//	}
//
//
//	public static String nvl(Object input, String nullValue) {
//		if (input == null)
//			return nullValue;
//		return input.toString();
//	}
//
//	public static String replaceAll(String source, String find, String replace) {
//		if ((find == null) || (find.length() == 0))
//			return source;
//		int offset = 0;
//		int lastOffset = 0;
//		StringBuilder result = new StringBuilder();
//		while ((offset = source.indexOf(find, offset)) >= 0) {
//			result.append(source.substring(lastOffset, offset));
//			result.append(replace);
//			offset += find.length();
//			lastOffset = offset;
//		}
//		result.append(source.substring(lastOffset, source.length()));
//		return result.toString();
//	}
//
//	public static String normalizeUnicode(String stringInput) {
//		String convert = "ĂÂÀẰẦÁẮẤẢẲẨÃẴẪẠẶẬỄẼỂẺÉÊÈỀẾẸỆÔÒỒƠỜÓỐỚỎỔỞÕỖỠỌỘỢƯÚÙỨỪỦỬŨỮỤỰÌÍỈĨỊỲÝỶỸỴĐăâàằầáắấảẳẩãẵẫạặậễẽểẻéêèềếẹệôòồơờóốớỏổởõỗỡọộợưúùứừủửũữụựìíỉĩịỳýỷỹỵđ";
//		String To = "AAAAAAAAAAAAAAAAAEEEEEEEEEEEOOOOOOOOOOOOOOOOOUUUUUUUUUUUIIIIIYYYYYDaaaaaaaaaaaaaaaaaeeeeeeeeeeeooooooooooooooooouuuuuuuuuuuiiiiiyyyyyd";
//		for (int i = 0; i < To.length(); i++) {
//			stringInput = stringInput.replace(convert.charAt(i), To.charAt(i));
//		}
//		return stringInput;
//	}
//
//	public static boolean isEmpty(String str) {
//		if(str == null) {
//			return true;
//		}
//		return str.length() == 0;
//	}
//
//	public static String toString(Object o) {
//		if(o == null) {
//			return "";
//		}
//		return o.toString();
//	}
//}
