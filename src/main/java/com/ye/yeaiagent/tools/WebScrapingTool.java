package com.ye.yeaiagent.tools;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;

/**
 * 网页抓取工具
 */
public class WebScrapingTool {
    @Tool(description = "抓取网页内容")
    public String scrapeWebPage(@ToolParam(description = "抓取的网页url") String url){
        Document document = null;
        try {
            document = Jsoup.connect(url).get();
        } catch (IOException e) {
            return "抓取网页内容失败:" + e.getMessage();
        }
        return document.toString();
    }
}
