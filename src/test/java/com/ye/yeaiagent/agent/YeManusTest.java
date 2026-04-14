package com.ye.yeaiagent.agent;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class YeManusTest {
    @Resource
    private YeManus yeManus;

    @Test
    public void run(){
        String prompt = "我的另一半住在深圳市罗湖区晒布地铁站附近,请你帮我推荐一个该附近的约会地点!";
        String result = yeManus.run(prompt);
        Assertions.assertNotNull(result);
    }
}