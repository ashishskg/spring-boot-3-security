package com.eazybytes.eazyschool.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC configuration for registering simple view controllers.
 *
 * <p>This class uses {@link org.springframework.web.servlet.config.annotation.WebMvcConfigurer}
 * to map specific URLs directly to view names without implementing full controller classes.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Registers view controllers that forward directly to template/view names.
     *
     * @param registry registry used to add view controllers
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/courses").setViewName("courses");
        registry.addViewController("/about").setViewName("about");
    }

}
