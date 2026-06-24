package com.yaatraa.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class UploadResourceConfig implements WebMvcConfigurer {

  private final Path uploadDir;

  public UploadResourceConfig(@Value("${yaatraa.upload.dir:./uploads}") String uploadDir) {
    this.uploadDir = Paths.get(uploadDir).toAbsolutePath();
  }

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    registry
        .addResourceHandler("/uploads/**")
        .addResourceLocations(uploadDir.toUri().toString());
  }
}
