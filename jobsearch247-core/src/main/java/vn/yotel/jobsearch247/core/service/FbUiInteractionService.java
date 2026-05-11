package vn.yotel.jobsearch247.core.service;

import com.codeborne.selenide.SelenideElement;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vn.yotel.commons.context.AppContext;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.model.pages.GroupPage;
import vn.yotel.jobsearch247.core.model.pages.LoginPage;
import vn.yotel.jobsearch247.core.model.ui.PostUiRepresentation;
import vn.yotel.jobsearch247.core.repository.DaoUtils;
import vn.yotel.jobsearch247.core.repository.FbGroupPostRepo;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class FbUiInteractionService {

    private Logger logger = LoggerFactory.getLogger(FbUiInteractionService.class);
    
    LoginPage loginPage;
    GroupPage groupPage;
    Integer postsBatchLoadPause = 5000;
    
    FbGroupPostRepo fbGroupPostRepo;

    public boolean logged = false;
    int limitScanOneGroup = 700;
    Long fbAccountScanId = 0l;

    public FbUiInteractionService() {}

    @PostConstruct
    public void initParam() {
        fbGroupPostRepo = (FbGroupPostRepo) AppContext.getBean("fbGroupPostRepo");
    }

    public FbUiInteractionService(LoginPage loginPage, GroupPage groupPage) {
        this.loginPage = loginPage;
        this.groupPage = groupPage;
//        this.fbGroupPostRepo = fbGroupPostRepo;
    }

    int amountPostEachFetchRetry = 30;
    public String fbGroupIdCurrent = "";

    @SneakyThrows
    public FbUiInteractionService login(String login, String pass){
        logger.info("before login FB");
        loginPage.doLogIn(login, pass);
        logger.info("Log into FB account");
        return this;
    }

    public Integer getPostsCount(){
        int size = groupPage.getAllPosts().size();
        logger.info("Quantity of POSTs on current page - '" + size + "'");
        return size;
    }

    public FbUiInteractionService setGroupUrl(String url){
        logger.info("Set FB group url to '" + url + "'");
        groupPage.setUrl(url);
        return this;
    }

    public FbUiInteractionService goToGroup(){
        groupPage.open();
        logger.info("Open group");
        return this;
    }

    public List<PostUiRepresentation> getAllPosts(){
        logger.info("Collect POSTs from FB ui");
        return groupPage.getAllPosts()
                .stream().map(e -> new PostUiRepresentation(e)).collect(Collectors.toList());
    }

    public List<FbGroupPost> fetchPostForGroup() {
        logger.info("Start fetchPostForGroup() for groupId: " + fbGroupIdCurrent);
        int minPostsNextAmount = 50, minPostsFirstFetch = 50, listAllPostsCurrentSize = 0;
        List<FbGroupPost> resultList = new ArrayList<>();
        boolean existNewPost = true;

//        // Lấy những posts đầu
//        List<PostUiRepresentation> groupPostJpaListByOneFetch = getPosts(minPostsFirstFetch);
//        listAllPostsCurrentSize = groupPostJpaListByOneFetch.size();
//        logger.debug("getPosts.size(): " + groupPostJpaListByOneFetch.size());
//        resultList.addAll(groupPostJpaListByOneFetch);
//        filterNewPostsAndSaveDb(groupPostJpaListByOneFetch);

        // Cuộn trang lấy tiếp posts
//        logger.debug("groupPostJpaListByOneFetch.size() before checkExistNewPosts anh while: " + groupPostJpaListByOneFetch.size());
//        existNewPost = checkExistNewPosts(groupPostJpaListByOneFetch);
//        logger.debug("existNewPost before while " + existNewPost);
        do {
            try {
                logger.info("New cycle get posts next");
                logger.info("Call getPostListNext("+listAllPostsCurrentSize+", "+minPostsNextAmount+")");
                // Lấy Post Ui next scrollIntoView
                List<PostUiRepresentation> postUiListNext = getPostUiListNext(listAllPostsCurrentSize, minPostsNextAmount);

                // set tổng số lựợng post trên trang
                listAllPostsCurrentSize = listAllPostsCurrentSize + postUiListNext.size();
                logger.info("listAllPostsCurrentSize = " + listAllPostsCurrentSize);

                // Lọc bỏ các bài post đã tồn tại
                logger.info("Call  = filterPostsExist");
                postUiListNext = filterPostsExist(postUiListNext);

                // convert PostUi -> GroupPostJpa
                logger.info("convert PostUi -> GroupPostJpa");
                List<FbGroupPost> postListNext = getGroupPostJpaListFromPostUiRepresentationList(postUiListNext);

                resultList.addAll(postListNext);
                existNewPost = checkExistNewPosts(postListNext);
                logger.debug("existNewPost: " + existNewPost);
                logger.info("Call filterNewPostsAndSaveDb(postListNext)");
                filterNewPostsAndSaveDb(postListNext);

                
                if (listAllPostsCurrentSize > limitScanOneGroup) {
                    logger.info("All posts size > limit scan size, (limit = " + limitScanOneGroup + "), this group stop scan, and next group");
                    existNewPost = false;
                }
            } catch (Exception e) {
                logger.error("{}", e);
                break;
            }
        } while (existNewPost);

        logger.info("End fetchPostForGroup() for groupId: " + fbGroupIdCurrent);
        return resultList;
    }

    private void filterNewPostsAndSaveDb(List<FbGroupPost> fbGroupPosts) {
        logger.info("filterNewPostsAndSaveDb groupPostJpas.size(): " + fbGroupPosts.size());
        List<FbGroupPost> newPostList = new ArrayList<>();
        for (FbGroupPost eachPost : fbGroupPosts) {
            if (!eachPost.isExist()) {
                newPostList.add(eachPost);
            }
        }

        logger.info("amount save new posts: " + newPostList.size());
        fbGroupPostRepo.save(newPostList);
    }

    public List<PostUiRepresentation> getPosts(Integer minPostsCount){
        try {
            List<SelenideElement> posts = groupPage.getAllPosts();
            logger.info("posts.size() found ne: " + posts.size());
            if (posts.size() >= minPostsCount) {
                logger.info("Found '" + posts.size() + "' POSTS. For proceeding prepare '" + posts.subList(0, minPostsCount-1).size() + "'");
                return wrapRawPosts(posts);
            }
            for (int i = 0; i < 20; i++){
                logger.debug("i = " + i);
                posts = getPostsWithRetry();
                logger.debug("posts.size() la: " + posts.size());
                if (posts.size() >= minPostsCount){
                    logger.debug("posts.size() >= minPostsCount:" + minPostsCount);
                    logger.info("Found '" + posts.size() + "' POSTS. For proceeding prepare '" + posts.subList(0, minPostsCount-1).size() + "'");
                    return wrapRawPosts(posts);
                }
            }
            throw new RuntimeException("Can't get all posts [search dip = 20 iterations, can't download '" + minPostsCount + "']." +
                    " Current posts quantity '" + posts.size() + "'!");
        } catch (Exception e) {
            logger.error("{}", e);
            return new ArrayList<>();
        }
    }

    private List<PostUiRepresentation> getPostUiListNext(Integer headElementNextIdx ,Integer minPostsCountNext) {
        List<SelenideElement> posts = new ArrayList<>();
        try {
            for (int i=0; i<100; i++){
                logger.debug("getPostUiListNext() | getPostsWithRetry() i = " + i);
                posts = getPostsWithRetry();
                logger.debug("fbGroupId: "+fbGroupIdCurrent+" | function getPostUiListNext(...) |  all posts size = " + posts.size() + " / " + (headElementNextIdx + minPostsCountNext));
                if (posts.size() >= (headElementNextIdx + minPostsCountNext)){
                    int amountAllPostsFound = posts.size();
                    List<SelenideElement> postsNew = new ArrayList<>();
                    for (int j = headElementNextIdx; j<amountAllPostsFound; j++) {
                        postsNew.add(posts.get(j));
                    }
                    logger.info("fbGroupId: "+fbGroupIdCurrent+" | function getPostUiListNext(...) | Found All posts has amount: '" + amountAllPostsFound + "' POSTS. For proceeding prepare '" + postsNew.size() + "'");

                    List<PostUiRepresentation> postUiRepresentationList = wrapRawPosts(postsNew);
                    return postUiRepresentationList;
                }
            }
            throw new RuntimeException("Can't get all posts [search dip = 100 iterations, can't download '" + minPostsCountNext + " next posts']." +
                    " Current posts quantity '" + posts.size() + "'!");
        } catch (Exception e) {
            logger.error("{}", e);
            return new ArrayList<>();
        }
    }

    private List<FbGroupPost> getGroupPostJpaListFromPostUiRepresentationList(List<PostUiRepresentation> postUiRepresentationList) {
        logger.info("Start getGroupPostJpaListFromPostUiRepresentationList() | postUiRepresentationList.size() = " + postUiRepresentationList.size());
        List<FbGroupPost> fbGroupPostList = new ArrayList<>();

        logger.info("Call doMapPostUiRepresentationTexDataToDto(...) for all PostUiRepresentation");
        postUiRepresentationList.forEach(uiPost -> {
            FbGroupPost post = DaoUtils.doMapPostUiRepresentationTexDataToDto((PostUiRepresentation) uiPost, fbAccountScanId);
            fbGroupPostList.add(post);
        });
        logger.info("End call doMapPostUiRepresentationTexDataToDto(...) for all PostUiRepresentation");

        logger.info("Start setExistStatusAll(groupPostJpaList);");
        setExistStatusAll(fbGroupPostList);
        logger.info("End setExistStatusAll(groupPostJpaList);");

        logger.info("End getGroupPostJpaListFromSelenideElementList() | groupPostJpaList.size() = " + fbGroupPostList.size());
        return fbGroupPostList;
    }

    private List<PostUiRepresentation> filterPostsExist(List<PostUiRepresentation> postUiList) {
        logger.info("Start filterPostsExist(...) | postUiList.size() = " + postUiList.size());
        List<PostUiRepresentation> resultList = new ArrayList<>();
        Pattern pattern = Pattern.compile("https://www.facebook.com/groups/([0-9]{1,})/permalink/([0-9]{1,})/");
        for (PostUiRepresentation postUi : postUiList) {
            Matcher matcher = pattern.matcher(postUi.fetchPostLink());
            Long fbPostId = null;
            if (matcher.find()) {
                fbPostId = Long.valueOf(matcher.group(2));
            }
            if (fbPostId != null) {
                FbGroupPost searchFromDb = fbGroupPostRepo.findByFbPostId(fbPostId);
                if (searchFromDb == null) {
                    resultList.add(postUi);
                }
            } else {
                resultList.add(postUi);
            }
        }
        logger.info("filterPostsExist(...) | resultList.size() = " + resultList.size());
        return resultList;
    }

    private boolean checkExistNewPosts(List<FbGroupPost> fbGroupPosts) {
        for (FbGroupPost eachPost : fbGroupPosts) {
            if (!eachPost.isExist() && eachPost.getFbPostId() != null) return true;
        }
        return  false;
    }

    private List<PostUiRepresentation> wrapRawPosts(List<SelenideElement> rawPosts){
       return rawPosts.stream().map(post -> new PostUiRepresentation(post) ).collect(Collectors.toList());
    }

    private List<FbGroupPost> setExistStatusAll(List<FbGroupPost> fbGroupPosts) {
        fbGroupPosts.forEach(groupPostJpa -> {
            if (groupPostJpa.getFbPostId() != null) {
                FbGroupPost searchFromDb = fbGroupPostRepo.findByFbPostId(groupPostJpa.getFbPostId());
                if (searchFromDb != null) {
                    groupPostJpa.setExist(true);
                } else {
                    groupPostJpa.setExist(false);
                }
            } else {
                groupPostJpa.setExist(false);
            }
        });
        return fbGroupPosts;
    }

    private List<SelenideElement> getPostsWithRetry() throws InterruptedException {
        for (int i = 0; i < 3; i++){
            try {
                return groupPage.getNewPostsBatch(postsBatchLoadPause);
            }catch (Error e){
//                postsBatchLoadPause = postsBatchLoadPause * 2;
                logger.warn("Fail to load POSTS batch! Time out for batches load will increase to '" + postsBatchLoadPause + "' and try again...");
//                Thread.sleep(5000);
//                try {
//                    return groupPage.getNewPostsBatch(postsBatchLoadPause);
//                } catch (Exception e1) {
//
//                }
            }
//            groupPage.open();
        }
        throw new RuntimeException("Fail to load posts butches after all attempts...");
    }

}
