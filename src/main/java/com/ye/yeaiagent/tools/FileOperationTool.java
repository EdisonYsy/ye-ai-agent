package com.ye.yeaiagent.tools;

import cn.hutool.core.io.FileUtil;
import com.ye.yeaiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 文件操作工具类 提供文件读取 写入功能
 */
public class FileOperationTool{

    private final String FILE_DIR = FileConstant.FILE_SAVE_DIR + "/file";

    @Tool(description = "读取特定的文件的内容")
    public String readFile(@ToolParam(description = "文件的名称") String fileName){
        // 1.定义读取文件路径
        String filePath = FILE_DIR + "/" + fileName;
        // 2.读取文件
        try{
            return "读取文件成功:" + FileUtil.readUtf8String(filePath);
        }catch (Exception e){
            return "读取文件失败:" + e.getMessage();
        }
    }
    @Tool(description = "将内容写入特定的文件")
    public String writeFile(@ToolParam(description = "文件的名称") String fileName,@ToolParam(description = "文件的名称") String content){
        String filePath = FILE_DIR + "/" + fileName;
        FileUtil.mkdir(FILE_DIR); // 创建目录 存在不创建

        try{
            FileUtil.writeUtf8String(content,filePath);
            return "写入文件成功:" + filePath;
        }catch (Exception e){
            return "写入文件失败:" + e.getMessage();
        }
    }
}
