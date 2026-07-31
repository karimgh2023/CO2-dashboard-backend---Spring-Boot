package com.transport.co2.config;

import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JpaConfig {

    @Bean
    HibernatePropertiesCustomizer ltrmsNamingStrategy() {
        return properties -> properties.put(
                "hibernate.physical_naming_strategy",
                PhysicalNamingStrategyStandardImpl.class.getName());
    }
}
