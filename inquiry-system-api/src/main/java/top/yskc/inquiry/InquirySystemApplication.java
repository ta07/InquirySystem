package top.yskc.inquiry;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 询价系统启动类
 */
@EnableAsync
@SpringBootApplication
@MapperScan("top.yskc.inquiry.modules.**.infrastructure.mapper")
public class InquirySystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(InquirySystemApplication.class, args);
    }
}
