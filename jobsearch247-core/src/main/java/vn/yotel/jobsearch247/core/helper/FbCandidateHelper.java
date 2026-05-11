package vn.yotel.jobsearch247.core.helper;

import vn.yotel.jobsearch247.core.jpa.FbCandidate;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FbCandidateHelper {
    private static String randomInfo(String[] infoRandoms, int percent) {
        Random r = new Random();
        int maxNumberRandom = 10;
        List<String> infoResults = new ArrayList<>(infoRandoms.length);
        for (String stringRandom : infoRandoms) {
            int randomNumber = r.nextInt(maxNumberRandom) + 1;
            if (randomNumber <= percent) {
                infoResults.add(stringRandom);
            }
        }
        return String.join(", ", infoResults);
    }

    public static void updateInfo(FbCandidate fbCandidate) {
        String[] infoRandoms = new String[]{"xe máy", "laptop"};
        String prefixText = "Có";
        // percent from 1 to 10 : rate random from 10 to 100%
        int percentRandomInfo = 9;

        if (fbCandidate == null) {
            fbCandidate = new FbCandidate();
        }
        String info = randomInfo(infoRandoms, percentRandomInfo);
        if (info.length() == 0) {
            info = infoRandoms[0];
        }
        fbCandidate.setInfo(prefixText + " " + info);
    }
}
