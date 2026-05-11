package vn.yotel.jobsearch247.api.employer.web.helper;

import org.springframework.util.CollectionUtils;
import vn.yotel.jobsearch247.api.employer.web.enums.AuthTypeEnum;
import vn.yotel.jobsearch247.api.employer.web.model.CandidateInfo;
import vn.yotel.jobsearch247.api.employer.web.requestDto.CandidateSearchCommonDto;
import vn.yotel.jobsearch247.core.util.TypeConvert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CandidateHelper {
    private static final String HIDDEN_PHONE_PART = "xxxxx";
    private static final int HIDDEN_PHONE_PART_LENGTH = HIDDEN_PHONE_PART.length();

    private static void hidePhoneNumber(CandidateInfo candidateInfo) {
        String phoneNumber = candidateInfo.getPhoneNumber();

        if (phoneNumber == null || phoneNumber.length() < HIDDEN_PHONE_PART_LENGTH) {
            return;
        }
        String hiddenPhone = phoneNumber.substring(0,
                phoneNumber.length() - HIDDEN_PHONE_PART_LENGTH) + HIDDEN_PHONE_PART;
        candidateInfo.setPhoneNumber(hiddenPhone);
    }

    public static void hideImportantInfo(List<CandidateInfo> candidateInfoList) {
        if (CollectionUtils.isEmpty(candidateInfoList)) {
            return;
        }

        for (CandidateInfo candidateInfo : candidateInfoList) {
            hidePhoneNumber(candidateInfo);
            candidateInfo.setFbUid(null);
            candidateInfo.setFbLink(null);
        }
    }

    public static List<CandidateInfo> parseCandidateBasic(CandidateSearchCommonDto candidateSearchCommonDto,
                                                          List<Object[]> objects, AuthTypeEnum authType) throws Exception {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<CandidateInfo> candidateBasicList = new ArrayList<>();
        String searchProvinceName = candidateSearchCommonDto.getProvinceName();
        Integer searchProvinceId = candidateSearchCommonDto.getProvinceId();
        for (Object[] object : objects) {
            CandidateInfo candidate = new CandidateInfo();
            candidate.setId(TypeConvert.parseObj(object[0], BigInteger.class));
            candidate.setFullName(TypeConvert.parseObj(object[1], String.class));
            candidate.setGender(TypeConvert.parseObj(object[2], Integer.class));
            candidate.setPhoneNumber(TypeConvert.parseObj(object[3], String.class));
            candidate.setFbUid(TypeConvert.parseObj(object[4], String.class));
            candidate.setInfo(TypeConvert.parseObj(object[5], String.class));
            candidate.setJobName(TypeConvert.parseObj(object[6], String.class));
            candidate.setJobId(TypeConvert.parseObj(object[7], BigInteger.class));

            String locationName = TypeConvert.parseObj(object[8], String.class);
            Integer locationId = TypeConvert.parseObj(object[9], Integer.class);

            if (locationId != null && locationId.compareTo(searchProvinceId) == 0) {
                candidate.setProvinceId(locationId);
                candidate.setProvinceName(locationName);
            } else if (locationId != null) {
                candidate.setProvinceId(searchProvinceId);
                candidate.setProvinceName(searchProvinceName);
                candidate.setDistrictId(locationId);
                candidate.setDistrictName(locationName);
            }

            candidate.setFbLink(TypeConvert.parseObj(object[10], String.class));
            candidate.setAvatarLink(TypeConvert.parseObj(object[11], String.class));
            candidate.setCreatedTime(TypeConvert.parseObj(object[12], Timestamp.class));

            if (authType == AuthTypeEnum.VIP_ACTIVE) {
                candidate.setSaved(object[13] != null);
                candidate.setCandidateId(TypeConvert.parseObj(object[14], BigInteger.class));
            }


            candidateBasicList.add(candidate);
        }
        return candidateBasicList;
    }

    public static List<CandidateInfo> parseCandidateAllInfo(List<Object[]> objects, AuthTypeEnum authType) throws Exception {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<CandidateInfo> candidateBasicList = new ArrayList<>();
        for (Object[] object : objects) {
            CandidateInfo candidate = new CandidateInfo();
            candidate.setId(TypeConvert.parseObj(object[0], BigInteger.class));
            candidate.setFullName(TypeConvert.parseObj(object[1], String.class));
            candidate.setGender(TypeConvert.parseObj(object[2], Integer.class));
            candidate.setPhoneNumber(TypeConvert.parseObj(object[3], String.class));
            candidate.setFbUid(TypeConvert.parseObj(object[4], String.class));
            candidate.setInfo(TypeConvert.parseObj(object[5], String.class));
            candidate.setJobName(TypeConvert.parseObj(object[6], String.class));
            candidate.setJobId(TypeConvert.parseObj(object[7], BigInteger.class));

            if (object[10] == null) {
                candidate.setProvinceName(TypeConvert.parseObj(object[8], String.class));
                candidate.setProvinceId(TypeConvert.parseObj(object[9], Integer.class));
            } else {
                candidate.setDistrictName(TypeConvert.parseObj(object[8], String.class));
                candidate.setDistrictId(TypeConvert.parseObj(object[9], Integer.class));
                candidate.setProvinceName(TypeConvert.parseObj(object[10], String.class));
                candidate.setProvinceId(TypeConvert.parseObj(object[11], Integer.class));
            }

            candidate.setFbLink(TypeConvert.parseObj(object[12], String.class));
            candidate.setAvatarLink(TypeConvert.parseObj(object[13], String.class));
            candidate.setCreatedTime(TypeConvert.parseObj(object[14], Timestamp.class));

            if (authType == AuthTypeEnum.VIP_ACTIVE) {
                candidate.setSaved(object[15] != null);
                candidate.setCandidateId(TypeConvert.parseObj(object[16], BigInteger.class));
            }


            candidateBasicList.add(candidate);
        }
        return candidateBasicList;
    }
}