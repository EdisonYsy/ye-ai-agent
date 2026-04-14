package com.ye.yeaiagent.agent;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

/**
 * React 实现React架构 - 思考 - 行动
 *
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public abstract class ReActAgent extends BaseAgent{
    /**
     * 获取状态数据思考是否需要继续下一步行动
     * @return 是否需要继续执行行动 true需要 false不需要
     */
    public abstract boolean think();

    /**
     * 执行行动
     * @return 执行结果
     */
    public abstract String act();

    /**
     * 实现BaseAgent基类的每个步骤执行方法
     * @return
     */
    @Override
    public String step() {
        try{
            // 线思考
            boolean shouldAct = think();
            if(!shouldAct){
                return "思考完成 - 无需行动";
            }
            // 再行动
            return act();
        }catch(Exception e){
            e.printStackTrace();
            return "步骤执行失败:" + e.getMessage();
        }

    }
}
