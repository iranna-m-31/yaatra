package com.yaatraa;

import dev.restate.sdk.springboot.EnableRestate;
import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableRestate
@SpringBootApplication
public class YaatraaApplication {

  public static void main(String[] args) {
    TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    SpringApplication.run(YaatraaApplication.class, args);
  }
}
