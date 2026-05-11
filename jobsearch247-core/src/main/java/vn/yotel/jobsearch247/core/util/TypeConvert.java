package vn.yotel.jobsearch247.core.util;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TypeConvert {
    public static <T> T parseObj(Object object, Class<T> className) throws Exception {
        if (object == null) {
            return null;
        }
        if (object.getClass().getName().equals(className.getName())) {
            return (T) object;
        } else {
            String message = String.format("Object has type %s, can't cast to %s", object.getClass().getName(), className.getName());
            log.error("", message);
            throw new ClassCastException(message);
        }

    }

    public static <T> T parseObj(Object object, Class<T> className, T defaultValue) throws Exception {
        if (object == null) {
            return defaultValue;
        }
        return parseObj(object, className);
    }
}
