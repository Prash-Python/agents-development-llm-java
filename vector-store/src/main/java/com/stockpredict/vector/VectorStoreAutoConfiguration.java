package com.stockpredict.vector;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * Auto-configuration entry point. Importing this module from a Spring Boot
 * app will activate the vector-store beans (embedding repository, etc.).
 */
@AutoConfiguration
@ComponentScan(basePackageClasses = VectorStoreAutoConfiguration.class)
public class VectorStoreAutoConfiguration {
}
