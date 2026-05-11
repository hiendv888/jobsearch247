package vn.yotel.jobsearch247.core.service.impl;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import vn.yotel.jobsearch247.core.service.CookieService;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.StringTokenizer;

@Service(value = "cookieService")
public class CookieServiceImpl implements CookieService {
    Logger logger = LoggerFactory.getLogger(CookieServiceImpl.class);

    String pathDirectoryCookie="/home/hoatran/YotelWorkSpace/jobsearch247/cookies/";

    @Override
    public void saveCookieForAccountFb(Long fbAccountId) {
        // create file named Cookies to store Login Information
        File file = new File(pathDirectoryCookie+ fbAccountId +"_cookies.data");
        try
        {
            // Delete old file if exists
            file.delete();
            file.createNewFile();
            FileWriter fileWrite = new FileWriter(file);
            BufferedWriter Bwrite = new BufferedWriter(fileWrite);

            WebDriver driver = WebDriverRunner.getWebDriver();
//            WebDriver driver=new ChromeDriver();
            // loop for getting the cookie information
            for(Cookie ck : driver.manage().getCookies())
            {
                Bwrite.write((ck.getName()+";"+ck.getValue()+";"+ck.getDomain()+";"+ck.getPath()+";"+ck.getExpiry()+";"+ck.isSecure()));
                Bwrite.newLine();
            }
            Bwrite.close();
            fileWrite.close();

        }
        catch(Exception ex)
        {
            ex.printStackTrace();
        }
    }

    @Override
    public void setCookieForAccountFb(Long fbAccountId) {
        try{
            WebDriver driver = WebDriverRunner.getWebDriver();
            Selenide.open("https://www.google.com/");
            SimpleDateFormat sdf = new SimpleDateFormat("E MMM dd HH:mm:ss z yyyy");
            File file = new File(pathDirectoryCookie+ fbAccountId +"_cookies.data");
            FileReader fileReader = new FileReader(file);
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            String strline;
            while((strline=bufferedReader.readLine())!=null){
                StringTokenizer token = new StringTokenizer(strline,";");
                while(token.hasMoreTokens()){
                    String name = token.nextToken();
                    logger.info("name= '" + name + "'");
                    String value = token.nextToken();
                    logger.info("value= '" + value + "'");
                    String domain = token.nextToken();
                    logger.info("domain= '" + domain + "'");
                    String path = token.nextToken();
                    logger.info("path= '" + path + "'");
                    Date expiry = null;

                    String val;
                    if(!(val=token.nextToken()).equals("null"))
                    {
                        logger.info("val= '" + val + "'");
                        expiry = sdf.parse(val);
                    }
                    Boolean isSecure = new Boolean(token.nextToken()).booleanValue();
//                    Cookie ck = new Cookie(name,value,domain,path,expiry,isSecure);
                    Cookie ck = new Cookie(name,value);
                    System.out.println(ck);

                    driver.manage().addCookie(ck); // This will add the stored cookie to your current session
                }
            }

//            Cookie cookie = new Cookie("mycookie", "123456789123");
//            driver.manage().addCookie(cookie);
        }catch(Exception ex){
            ex.printStackTrace();
        }
    }
}
