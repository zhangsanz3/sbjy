package org.jeecg.modules.system.util;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import javax.servlet.http.HttpServletRequest;

import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.modules.flow.entity.FlowInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.hutool.core.io.resource.ResourceUtil;


/**
 * Created by xiaojian on 2017/9/1.
 */
public class HttpUtil {

    private static Logger logger = LoggerFactory.getLogger(HttpUtil.class);
    
    private static final String READ_FAILED = "{\"result\":\"read failed!\"}";
    
  /*  public static final String fileName = "flowable.properties";

    public static PropertiesConfiguration cfg = null;

    static {
        try {
            cfg = new PropertiesConfiguration(fileName);
        } catch (ConfigurationException e) {
            e.printStackTrace();
        }
        // 当文件的内容发生改变时，配置对象也会刷新
        cfg.setReloadingStrategy(new FileChangedReloadingStrategy());
    }
    */
    public static String getData(HttpServletRequest req,String data,FlowInterface flowableInterface){
        String url ="http://localhost:9100/" + flowableInterface.getUrl();
        if (url==null){
            return READ_FAILED;
        }
        if(flowableInterface.getUrl().startsWith("/")){
        	return READ_FAILED;
        }
        
        String responseData = getRequest(req,data,url,flowableInterface.getMethod());
        logger.info("response---------------->"+responseData);
        responseData =  responseData.replaceAll("null", "--");
        return responseData;
    }

    //发送请求
    public static String getRequest(HttpServletRequest req, String data,String url,String type){
        CloseableHttpClient httpClient = HttpClients.createDefault();//.custom().setDefaultCookieStore(cookieStore).build();
        HttpResponse httpResponse=null;
        try {
            if (type.equalsIgnoreCase("get")) {
                HttpGet httpGet = new HttpGet(getURI(url, data));
                httpGet.addHeader("X-Access-Token", JwtUtil.getUserNameByToken(req));
                httpGet.addHeader("X-UID", JwtUtil.getUserIdByToken(req));
                //httpGet.addHeader(new BasicHeader("Cookie",cookies(req)));
                logger.info("访问地址---------------->" + httpGet.getURI());
                 httpResponse = httpClient.execute(httpGet);
            } else if (type.equalsIgnoreCase("post")) {
                HttpPost httpPost = new HttpPost(url);
                httpPost.addHeader("X-Access-Token", JwtUtil.getUserNameByToken(req));
                httpPost.addHeader("X-UID", JwtUtil.getUserIdByToken(req));
                httpPost.setEntity(new StringEntity(data, "UTF-8"));
                logger.info("访问地址---------------->" + httpPost.getURI());
            }
        }catch (IOException e){
                e.printStackTrace();
        }
        return getResponse(httpResponse);
    }
    public static String cookies(HttpServletRequest req){
    	if(req == null ){
    		return "";
    	}
    	String result = "";
    	/*Cookie[] cookies = req.getCookies();
    	for (Cookie cookie : cookies) {
			if(cookie.getName().equals("JSESSIONID")){
				result += "JSESSIONID="+cookie.getValue()+"; ";
			}
		}*/
    	result = "X-Access-Token="+JwtUtil.getUserNameByToken(req);//   req.getSession().getAttribute("flowableSessionId");
    	System.out.println(result);
    	return result;
    }
    //获得返回数据
    public static String getResponse(HttpResponse response){
        String responseData="{\"result\":\"访问失败!\",\"respCode\":\"1000\"}";
        if (response!=null){
            int statusCode = response.getStatusLine().getStatusCode();
            switch (statusCode){
                case 200:
                    try {
                        responseData=EntityUtils.toString(response.getEntity(),"UTF-8");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                break;
                case 404:
                    responseData="{\"result\":\"404!请求的网页不存在!\",\"respCode\":\"1000\"}";
                break;
                case 500:
                    responseData="{\"result\":\"500!服务不可用!\",\"respCode\":\"1000\"}";
                break;
            }
        }
        return responseData;
    }

    //生成URI
    public static URI getURI(String url,String data){
        URI uri = null;
        try {
            uri = new URIBuilder(url)
                    .setParameter("json",data)
                    .build();
        }catch (URISyntaxException e){
            e.printStackTrace();
        }
        return uri;
    }
/*
   
    // 读String
    public static String getUrl(String key) {
        return cfg.getString(key);
    }*/
}
