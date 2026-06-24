package com.yaatraa;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

class OpenApiWireSchemaValidationTest {

  @Test
  void bundledOpenApiSpecIsOnClasspath() throws Exception {
    ClassPathResource resource = new ClassPathResource("openapi/openapi.json");
    assertThat(resource.exists()).isTrue();
    try (InputStream in = resource.getInputStream()) {
      assertThat(in.readAllBytes().length).isGreaterThan(1000);
    }
  }
}
