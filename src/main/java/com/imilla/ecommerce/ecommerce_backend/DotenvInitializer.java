package com.imilla.ecommerce.ecommerce_backend;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;

@SuppressWarnings("removal")
public class DotenvInitializer implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Dotenv dotenv = Dotenv.load();
        dotenv.entries().forEach(entry -> environment.getSystemProperties().put(entry.getKey(), entry.getValue()));
    }
}
