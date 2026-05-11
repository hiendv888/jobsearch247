package vn.yotel.jobsearch247.scan_comments.util;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import org.apache.commons.beanutils.BeanUtils;
import org.springframework.data.domain.Page;
/**
 *
 * @author loind
 *	chỉ sử dụng trong jersey context
 */
public class ResponseData implements  Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 1L;

    int status = 200;
    String message;

    Timestamp timestamp = new Timestamp(Calendar.getInstance().getTimeInMillis());

    Object content;

    PageInfo pageInfo;

    /**
     * Class của TO
     */
    @SuppressWarnings("rawtypes")
    Class cls;

    Map<String,String> errors;

    @SuppressWarnings("rawtypes")
    public static ResponseData responseData(final Object content,Class cls) {
        ResponseData responseData = new ResponseData(cls);
        responseData.setContent(content);
        responseData.build();
        return responseData;
    }

    public static ResponseData responseData(final int status) {
        ResponseData responseData = new ResponseData(null);
        responseData.setStatus(status);
        responseData.build();
        return responseData;
    }

    public static ResponseData responseData(final int status,final String message) {
        ResponseData responseData = new ResponseData(null);
        responseData.setStatus(status);
        responseData.setMessage(message);
        responseData.build();
        return responseData;
    }

    public ResponseData() {
        this.status = 200;
//		this.message = "OK";
    }

    public ResponseData(int status, String message) {
        this.status = status;
        this.message = message;
    }

    @SuppressWarnings("rawtypes")
    public ResponseData(Class cls) {
        this.cls = cls;
    }

    /**
     *
     * @param page Page Items
     * @param cls
     */
    @SuppressWarnings({ "rawtypes" })
    public ResponseData(final Page page,Class cls) {
        this.build(page, cls);
    }
    /**
     *
     * @param content Object item
     * @param cls
     */
    @SuppressWarnings("rawtypes")
    public ResponseData(final Object content, Class cls) {
        this.build(content, cls);
    }

    /**
     * Page contain of items and page metadata
     * @param page
     * @param cls
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private void build(final Page page,Class cls) {
//		if(page == null || cls ==null){
        if(page == null){
            return;
        }
        this.pageInfo = new PageInfo();
        this.pageInfo.setNumber(page.getNumber());
        this.pageInfo.setNumberOfElements(page.getNumberOfElements());
        this.pageInfo.setSize(page.getSize());
        this.pageInfo.setTotalElements(page.getTotalElements());
        this.pageInfo.setTotalPages(page.getTotalPages());
        this.pageInfo.setFirst(page.isFirst());
        this.pageInfo.setLast(page.isLast());

        List list = page.getContent();
        if(cls == null){
            this.content = list;
            return;
        }
        List dtoList = new ArrayList();
        Object dto = null; // cls.newInstance();
        for(Object e:list){
            try {
                dto = cls.newInstance();
                BeanUtils.copyProperties(dto, e);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            if(dto != null){
                dtoList.add(dto);
            }
        }
        this.content = dtoList;
    }

    /**
     * Single Item
     * @param content
     * @param cls
     */

    @SuppressWarnings("rawtypes")
    private void build(final Object content, Class cls) {
//		if(content == null || cls ==null){
        if(content == null){
            return ;
        }
        if(cls == null){
            this.content = content;
            return;
        }
        Object dto = null;
        try {
            dto = cls.newInstance();
            BeanUtils.copyProperties(dto, content);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        this.content = dto;
    }

    /**
     * fix list items
     * @param items
     * @param cls
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private void build(final List items,Class cls) {
//		if(items == null || items.isEmpty() || cls ==null){
        if(items == null || items.isEmpty()){
            return;
        }
        if(cls == null){
            this.content = items;
            return;
        }
        this.pageInfo = new PageInfo();
        this.pageInfo.setNumber(0); // page number
        this.pageInfo.setNumberOfElements(items.size());
        this.pageInfo.setSize(items.size());
        this.pageInfo.setTotalElements(items.size());
        this.pageInfo.setTotalPages(1);
        this.pageInfo.setFirst(true);
        this.pageInfo.setLast(true);

        List dtoList = new ArrayList();
        Object dto = null; // cls.newInstance();
        for(Object e:items){
            try {
                dto = cls.newInstance();
                BeanUtils.copyProperties(dto, e);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            if(dto != null){
                dtoList.add(dto);
            }
        }
        this.content = dtoList;
    }

    /**
     *
     */
    @SuppressWarnings("rawtypes")
    public ResponseData build() {
        if(this.content instanceof Page){
            Page page = (Page) this.content;
            this.build(page, this.cls);
        }
        else if(this.content instanceof List){
            List items = (List) this.content;
            this.build(items, cls);
        }else{
            this.build(this.content, this.cls);
        }
        // xu ly status, message
        if(this.message == null || this.message.isEmpty()){
            try{
                this.message = HttpStatus.valueOf(this.status).getReasonPhrase();
            }catch(IllegalArgumentException e){
                e.printStackTrace();
            }
        }
        return this;
    }


    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getContent() {
        return content;
    }

    public void setContent(Object content) {
        this.content = content;
    }


    public PageInfo getPageInfo() {
        return pageInfo;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }


    /**
     *
     * Page metadata
     *
     */
    class PageInfo{

        //		sort
        int numberOfElements;
        int totalPages;
        long totalElements;
        int size;
        int number;
        boolean first;
        boolean last;

        public int getNumberOfElements() {
            return numberOfElements;
        }
        public void setNumberOfElements(int numberOfElements) {
            this.numberOfElements = numberOfElements;
        }
        public int getTotalPages() {
            return totalPages;
        }
        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }
        public long getTotalElements() {
            return totalElements;
        }
        public void setTotalElements(long totalElements) {
            this.totalElements = totalElements;
        }
        public int getSize() {
            return size;
        }
        public void setSize(int size) {
            this.size = size;
        }
        public int getNumber() {
            return number;
        }
        public void setNumber(int number) {
            this.number = number;
        }
        public boolean isFirst() {
            return first;
        }
        public void setFirst(boolean first) {
            this.first = first;
        }
        public boolean isLast() {
            return last;
        }
        public void setLast(boolean last) {
            this.last = last;
        }
        @Override
        public String toString() {
            return "PageInfo [numberOfElements=" + numberOfElements
                    + ", totalPages=" + totalPages + ", totalElements="
                    + totalElements + ", size=" + size + ", number=" + number
                    + ", first=" + first + ", last=" + last + "]";
        }
    }


    @Override
    public String toString() {
        return "ResponseData [status=" + status + ", message=" + message
                + ", createdTime=" + timestamp + ", content=" + content
                + ", pageInfo=" + pageInfo + "]";
    }

}
