import vn.yotel.jobsearch247.core.util.StringUtils;

public class Main {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String test = "[\"kinh_doanh\",\"KINH_DOANH\",\"Kinh_Doanh\"]";
		String segment = "KINH_doanh";
		if(org.apache.commons.lang3.StringUtils.containsIgnoreCase(test, segment)) {
			System.out.println("aaa");
		} else {
			System.out.println("bbbb");
		}
	}

}
