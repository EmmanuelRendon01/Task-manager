package com.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Integration tests for the Task Manager application.
 * <p>
 * These tests load the full Spring application context to verify
 * that all components are correctly configured and wired together.
 * </p>
 * <p>
 * Unlike unit tests, integration tests:
 * <ul>
 *   <li>Load the complete Spring context (@SpringBootTest)</li>
 *   <li>Test real interactions between components</li>
 *   <li>Use actual database (H2 in-memory for tests)</li>
 *   <li>Are slower but provide higher confidence in the system</li>
 * </ul>
 * </p>
 
 */
@SpringBootTest
class ApplicationTests {

    /**
     * Verifies that the Spring application context loads successfully.
     * <p>
     * This test ensures all beans are correctly configured and
     * there are no circular dependencies or missing configurations.
     * </p>
     */
    @Test
    void contextLoads() {
    }

}
