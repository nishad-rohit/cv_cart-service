package org.canivora.utils;

import java.util.Locale;
import java.util.ResourceBundle;
import org.springframework.stereotype.Component;

@Component
public class MessageUtil {


    public String getMessage(String code, String localeStr) {
    	Locale locale;
    	ResourceBundle bundle = null ;
        if ("AR".equalsIgnoreCase(localeStr)) {
        	locale = Locale.forLanguageTag(localeStr); // Handles "ar" correctly  // Arabic locale
        } else {
            locale = Locale.ENGLISH;  // Default to English
        }
        bundle = ResourceBundle.getBundle("cartConstant", locale);
        // If key is not found, return a default message
        return bundle.getString(code);
    }
    
}
