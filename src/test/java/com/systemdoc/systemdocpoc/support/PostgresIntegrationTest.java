package com.systemdoc.systemdocpoc.support;

import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
public abstract class PostgresIntegrationTest {
}
