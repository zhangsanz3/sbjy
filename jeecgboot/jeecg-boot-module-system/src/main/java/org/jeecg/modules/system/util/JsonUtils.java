package org.jeecg.modules.system.util;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;


public class JsonUtils {
    private final static Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss").create();
   // private static XMLSerializer xmlserializer = new XMLSerializer();
    
    public static Gson getInstance(){
        return gson;
    }
    //使用Gson进行解析Bean
    public static <T> T getBean(String jsonString, Class<T> cls) {
        T t = null;
        try {
            t = gson.fromJson(jsonString, cls);
        } catch (Exception e) {
            // TODO: handle exception
        }
        return t;
    }
    // 使用Gson进行解析 List<Beans>
    public static <T> List<T> getBeans(String jsonString, Class<T> cls) {
        List<T> list = new ArrayList<T>();
        try {
            list = gson.fromJson(jsonString, new TypeToken<List<T>>() {
            }.getType());
        } catch (Exception e) {
        }
        return list;
    }
    /** 
     * 对象转换成json字符串 
     * @param obj  
     * @return  
     */  
    public static String toJson(Object obj) {  
    	try{
    	      return gson.toJson(obj);  
    	}catch(Exception e){
    		e.printStackTrace();
    		
    	}
    	return null;
    }  
    
    /** 
     * 对象转换成json字符串 
     * @param obj  
     * @return  
     */  
    public static String toJson(String key ,Object obj) {  
    	try{
    		  Map map = new HashMap();
    		  map.put(key, obj);
    	      return gson.toJson(map);  
    	}catch(Exception e){
    		e.printStackTrace();
    		
    	}
    	return null;
    }  
  
    /** 
     * json字符串转成对象 
     * @param str   
     * @param type 
     * @return  
     */  
    public static Object fromJsonToObject(String str, Type type) {  
    	try{
    	     return gson.fromJson(str, type);  
    	}catch(Exception e){
    		e.printStackTrace();
    	}
       return null;
    }  
  
    /** 
     * json字符串转成对象 
     * @param str   
     * @param type  
     * @return  
     */  
    public static Object fromJsonToObject(String str, Class type) {  
    	try{
    	      return gson.fromJson(str, type);  
    	}catch(Exception e){
    		e.printStackTrace();
    	}
    	return null;
    }  

}