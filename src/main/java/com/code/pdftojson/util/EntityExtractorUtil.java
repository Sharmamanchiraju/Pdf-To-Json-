package com.code.pdftojson.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EntityExtractorUtil {

    public static Map<String,List<String>> extractEntities(String text){
        Map<String,List<String>> entities = new HashMap<>();
        
        entities.put("phones", extract(text, "(\\+91[- ]?)?[6-9][0-9]{9}"));
        entities.put("emails", extract(text, "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+"));
        entities.put("dates", extract(text, "\\d{2}[-/]\\d{2}[-/]\\d{4}"));
        entities.put("amounts", extract(text, "Rs\\.\\s?[0-9,]+"));

        return entities;
    }    
    private static List<String> extract(String text,String regex){
        List<String> matches=new ArrayList<>();
        Matcher matcher=Pattern.compile(regex).matcher(text);
        while(matcher.find()){
            matches.add(matcher.group());
        }
        return matches;
    }
}
