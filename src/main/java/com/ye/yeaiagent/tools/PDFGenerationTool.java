package com.ye.yeaiagent.tools;

import cn.hutool.core.io.FileUtil;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.ye.yeaiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;

/**
 * PDF生成工具类
 */
public class PDFGenerationTool {
    @Tool(description = "根据给定内容生成PDF文档",returnDirect = true)
    public String generatePDF(@ToolParam(description = "生成PDF文档的名字") String fileName,@ToolParam(description = "PDF文档的内容") String content){
        // 1.获取保存pdf的目录以及生成的文件名
        String fileDir = FileConstant.FILE_SAVE_DIR + "/pdf";
        String filePath = fileDir + "/" + fileName;
        // 2.
        try{
            FileUtil.mkdir(fileDir);
            try(PdfWriter writer = new PdfWriter(filePath);
                PdfDocument pdf = new PdfDocument(writer);
                Document document = new Document(pdf)
            ){
                PdfFont font = PdfFontFactory.createFont("STSongStd-Light","UniGB-UCS2-H");
                document.setFont(font);
                Paragraph paragraph = new Paragraph(content);
                document.add(paragraph);
            }
            return "PDF文档生成成功:" + filePath;
            }catch(IOException e){
            return "PDF文档生成失败:" + e.getMessage();
        }
    }
}
