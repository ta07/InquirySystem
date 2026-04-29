package top.yskc.inquiry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 询价系统应用上下文加载测试
 */
@SpringBootTest
@ActiveProfiles("test")
public class InquirySystemApplicationTest {

    @Test
    void contextLoads() {
        // 验证 Spring Boot 应用上下文能正常启动
    }
}
