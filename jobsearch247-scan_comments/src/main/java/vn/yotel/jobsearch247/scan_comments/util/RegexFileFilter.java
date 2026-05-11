package vn.yotel.jobsearch247.scan_comments.util;

import java.io.File;
import java.io.FileFilter;
import java.util.regex.Pattern;

public class RegexFileFilter  implements FileFilter {
    private String wildcard;
    private boolean includeDirectory;
    Pattern filterPattern;

    public RegexFileFilter(String wildcard, boolean includeDirectory) {
        this.wildcard = wildcard;
        this.includeDirectory = includeDirectory;
        filterPattern = Pattern.compile(wildcard);
    }

    public boolean accept(File file) {
        if (file.isDirectory()) {
            if (this.includeDirectory)
                return true;
            return false;
        }
        return filterPattern.matcher(file.getName()).find();
    }
}
