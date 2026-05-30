package com.yuno.paymentorchestrattion;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.autoconfigure.exclude=" +
        "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration," +
        "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration," +
        "org.springframework.boot.data.jpa.autoconfigure.JpaRepositoriesAutoConfiguration," +
        "org.springframework.boot.data.redis.autoconfigure.RedisAutoConfiguration," +
        "org.springframework.boot.data.redis.autoconfigure.RedisRepositoriesAutoConfiguration"
})
class ApplicationTests {

    @Test
    void contextLoads() {
    }

}
