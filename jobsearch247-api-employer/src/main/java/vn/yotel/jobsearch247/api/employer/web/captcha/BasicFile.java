package vn.yotel.jobsearch247.api.employer.web.captcha;

import lombok.Data;

@Data
public class BasicFile {
    private String fileName;
    private String fileNameWithoutExtension;
    private String folderPath;
    private String extension;
    private String filePath;
}
