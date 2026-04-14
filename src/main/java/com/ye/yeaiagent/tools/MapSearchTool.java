package com.ye.yeaiagent.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.HashMap;
import java.util.Map;

/**
 * 地图信息搜索工具类
 */
public class MapSearchTool {
    private static final String GECODE_URL = "https://restapi.amap.com/v3/geocode/geo?parameters";
    private static final String WALKING_ROUTE_URL = "https://restapi.amap.com/v3/direction/walking?parameters";

    private final String apiKey;


    public MapSearchTool(String apiKey){
        this.apiKey = apiKey;
    }


    public String getGecode(String address){
        // 1.搭建获取地点经纬度的
        Map<String, Object> locationParamMap = new HashMap<>();
        locationParamMap.put("key",apiKey);
        locationParamMap.put("address",address);
        String response = HttpUtil.get(GECODE_URL, locationParamMap);

        JSONObject jsonObject = JSONUtil.parseObj(response);
        // ========== 新增：取出location坐标 ==========
        JSONArray geocodes = jsonObject.getJSONArray("geocodes");
        // 安全校验：数组非空
        if (geocodes == null || geocodes.isEmpty()) {
            return "未查询到地址【" + address + "】的有效坐标";
        }
        // 取第一个匹配结果（高德默认按匹配度排序，第一个最准确）
        JSONObject firstGeo = geocodes.getJSONObject(0);
        String location = firstGeo.getStr("location");

        return location;
    }


    @Tool(description = "查找两个地点之间的步行路径")
    public String searchWalkingRouteBetweenLocations(@ToolParam(description = "起点地址 如:北京市朝阳公园") String originAddress,@ToolParam(description = "目的地地址 如:北京市海淀区中关村大厦") String destinationAdress){
        // 1.分别获取到两个地址的经纬度
        String  originAddressGecode = getGecode(originAddress);
        if(originAddressGecode == null)
            return "错误,无法识别出发地址:" + originAddress;
        String  destinationAddressGecode = getGecode(destinationAdress);
        if(destinationAdress == null)
            return "错误,无法识别目的地址:"  + destinationAdress;
        // 2.
        try{
            Map<String,Object> paramMap = new HashMap<>();
            paramMap.put("key",apiKey);
            paramMap.put("origin",originAddressGecode);
            paramMap.put("destination",destinationAddressGecode);
            String response = HttpUtil.get(WALKING_ROUTE_URL,paramMap);

            JSONObject jsonObject = JSONUtil.parseObj(response);


            JSONArray paths = jsonObject.getJSONObject("route").getJSONArray("paths");
            JSONObject firstPath = paths.getJSONObject(0);
            // 拿到所有步骤
            JSONArray steps = firstPath.getJSONArray("steps");

            // 拼接所有路径文字
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < steps.size(); i++) {
                JSONObject step = steps.getJSONObject(i);
                // 提取每一步的导航文字
                String instruction = step.getStr("instruction");
                sb.append((i+1) + ". " + instruction + "；");
            }

            return "调用成功:" + sb.toString();

        }catch (Exception e){
            return "调用失败:" + e.getMessage();
        }
    }

}
