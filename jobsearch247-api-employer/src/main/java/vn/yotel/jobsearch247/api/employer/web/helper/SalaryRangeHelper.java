package vn.yotel.jobsearch247.api.employer.web.helper;

import java.text.DecimalFormat;

public class SalaryRangeHelper {
    private static final String salarySingleFormat = " %sđ";
    private static final String salaryRangeFormat = "%sđ - %sđ";
    private static final DecimalFormat numberFormat = new DecimalFormat("###,###,###");

    public static String normalizeSalaryLabel(Integer salaryRankFrom, Integer salaryRankTo) {
        if (salaryRankFrom == null && salaryRankTo == null) {
            return SalaryRangeTitle.ALL.value();
        } else if (salaryRankFrom == null) {
            return SalaryRangeTitle.DOWN.value() + String.format(salarySingleFormat,
                    numberFormat.format(salaryRankTo));
        } else if (salaryRankTo == null) {
            return SalaryRangeTitle.UP.value() + String.format(salarySingleFormat,
                    numberFormat.format(salaryRankFrom));
        }

        return String.format(salaryRangeFormat, numberFormat.format(salaryRankFrom),
                numberFormat.format(salaryRankTo));
    }

    public static enum SalaryRangeTitle {
        ALL("Thỏa Thuận"), UP("Trên"), DOWN("Dưới");

        private final String value;

        private SalaryRangeTitle(String value) {
            this.value = value;
        }

        public String value() {
            return this.value;
        }
    }
}
