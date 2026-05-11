package vn.yotel.jobsearch247.cms.helper;

import org.apache.commons.collections.CollectionUtils;
import vn.yotel.jobsearch247.cms.model.AccountCustomerBase;
import vn.yotel.jobsearch247.cms.model.CandidateJobBase;
import vn.yotel.jobsearch247.core.util.TypeConvert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AccountCustomerHelper {
    public static List<AccountCustomerBase> parseAccountCustomer(List<Object[]> objects) {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<AccountCustomerBase> accountCustomerBaseList = new ArrayList<>();
        try {
            for (Object[] object : objects) {
                AccountCustomerBase accountCustomerBase = new AccountCustomerBase();

                accountCustomerBase.setId(TypeConvert.parseObj(object[0], BigInteger.class));
                accountCustomerBase.setUserId(TypeConvert.parseObj(object[1], BigInteger.class));
                accountCustomerBase.setFullName(TypeConvert.parseObj(object[2], String.class));
                accountCustomerBase.setPhoneNumber(TypeConvert.parseObj(object[3], String.class));
                accountCustomerBase.setEmail(TypeConvert.parseObj(object[4], String.class));
                accountCustomerBase.setLocationName(TypeConvert.parseObj(object[5], String.class ));
                accountCustomerBase.setAccountType(TypeConvert.parseObj(object[5], String.class ));
                accountCustomerBase.setCreatedDate(TypeConvert.parseObj(object[6], Timestamp.class ));
                accountCustomerBase.setStatus(TypeConvert.parseObj(object[7], Byte.class ));

                accountCustomerBaseList.add(accountCustomerBase);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return accountCustomerBaseList;
    }
}
