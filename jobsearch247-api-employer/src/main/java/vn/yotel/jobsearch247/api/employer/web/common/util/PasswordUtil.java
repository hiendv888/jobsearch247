package vn.yotel.jobsearch247.api.employer.web.common.util;

import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class PasswordUtil {

    public static String encryptPassword(final String password, String salt) throws Exception {
        SecretKey secretKey = null;
        byte[] keyBytes = salt.getBytes();
        secretKey = new SecretKeySpec(keyBytes, "HmacSHA1");
        try {
            Mac mac;
            mac = Mac.getInstance("HmacSHA1");
            mac.init(secretKey);
            byte[] text = password.getBytes();
            return new String(org.apache.commons.codec.binary.Base64.encodeBase64(mac.doFinal(text))).trim();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public static String encryptPasswordSHA256(final String password, String salt) throws Exception {
        SecretKey secretKey = null;
        byte[] keyBytes = salt.getBytes();
        secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        try {
            Mac mac;
            mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKey);
            byte[] text = password.getBytes();
            return new String(org.apache.commons.codec.binary.Base64.encodeBase64(mac.doFinal(text))).trim();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public static String doHashPassword(final String password, String salt) throws Exception {
        SecretKey secretKey = null;
        byte[] keyBytes = salt.getBytes();
        secretKey = new SecretKeySpec(keyBytes, "HmacSHA1");
        try {
            Mac mac;
            mac = Mac.getInstance("HmacSHA1");
            mac.init(secretKey);
            byte[] text = password.getBytes();
            return new String(org.apache.commons.codec.binary.Base64.encodeBase64(mac.doFinal(text))).trim();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public static String decryptPropertyValue(String encryptedPropertyValue) {
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        encryptor.setPassword("jasypt");
        String decryptedPropertyValue = encryptor.decrypt(encryptedPropertyValue);
        return decryptedPropertyValue;
    }
}
