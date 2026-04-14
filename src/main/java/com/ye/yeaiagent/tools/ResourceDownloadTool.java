package com.ye.yeaiagent.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.ye.yeaiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.File;

/**
 * 资源下载工具类 通过url下载文件
 */
public class ResourceDownloadTool {

    @Tool(description = "从给定的url地址中下载资源")
    public String downloadResource(@ToolParam(description = "url地址") String url,@ToolParam(description = "保存到本地目录的文件名") String fileName){
        // 1.定义文件保存的根目录路径
        String fileDir = FileConstant.FILE_SAVE_DIR + "/download";
        String filePath = fileDir + "/" + fileName;
        try{
            FileUtil.mkdir(fileDir);
            HttpUtil.downloadFile(url,new File(filePath));
            return "文件下载成功:" + filePath;
        }catch (Exception e){
            return "文件下载失败:" + e.getMessage();
        }
    }

}

