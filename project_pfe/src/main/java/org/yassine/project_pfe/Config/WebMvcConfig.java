package org.yassine.project_pfe.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map /assets/** to the actual file system path
        Path uploadPath = Paths.get("../front_pfe/public/assets").toAbsolutePath().normalize();
        String uploadAbsolutePath = uploadPath.toString();

        registry.addResourceHandler("/assets/**")
                .addResourceLocations("file:" + uploadAbsolutePath + "/");
    }
}
