package com.ye.yeaiagent.tools;


import org.springframework.ai.tool.annotation.Tool;

/**
 * 让自主规划智能体能够合理的中断 大模型判断任务完成调用返回任务结束
 */
public class TerminateTool {
    @Tool(description = "如果你觉得任务要完成了或者完不成,就调用该终止工具")
    public String doTerminate(){
        return "任务结束";
    }
}

