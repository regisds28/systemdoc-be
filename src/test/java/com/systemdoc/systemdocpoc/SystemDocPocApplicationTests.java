package com.systemdoc.systemdocpoc;

import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Tag("integration")
class SystemDocPocApplicationTests extends PostgresIntegrationTest {

    @Test
    void contextLoads() {
    }
}
