package vn.yotel.jobsearch247.core.model.pages;

import com.codeborne.selenide.*;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static vn.yotel.jobsearch247.core.model.ui.PostUiRepresentation.POST;

public class GroupPage extends AbstractPage {

    private String url;

    private Logger log = LoggerFactory.getLogger(GroupPage.class);

    public GroupPage(){

    }

    public GroupPage(String url){
        this.url = url;
    }

    public void open(){
        Selenide.open(url);
        $$x(POST).shouldHave(CollectionCondition.sizeGreaterThan(0));
        $x("//body").sendKeys(Keys.ESCAPE);
        $$x(POST).get(0).should(Condition.visible);
    }

    public List<SelenideElement> getAllPosts(){
        return $$x(POST);
    }

    public List<SelenideElement> getNewPostsBatch(Integer timeOut){
        log.info("                 GroupPage call scrollIntoView");
//        currentPostsBatch.get(currentPostsBatch.size() - 1).scrollIntoView(SCROLL_OPTION);
        WebDriver driver = WebDriverRunner.getWebDriver();
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollTo(0, document.body.scrollHeight)");

        log.info("                 GroupPage call scrollIntoView done!");
        List<SelenideElement> currentPostsBatch = getAllPosts();
        return $$x(POST).shouldHave(CollectionCondition.sizeGreaterThan(currentPostsBatch.size()), timeOut);
    }

    public void setUrl(String url){
        this.url = url;
    }

}
