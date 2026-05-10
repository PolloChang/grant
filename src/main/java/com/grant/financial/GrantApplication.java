package com.grant.financial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/** 類別說明。 */
@SpringBootApplication
public class GrantApplication extends SpringBootServletInitializer {

  @Override
  protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
    return application.sources(GrantApplication.class);
  }

  /**
   * 方法說明。
   *
   * @param args 參數 args
   */
  public static void main(String[] args) {
    SpringApplication.run(GrantApplication.class, args);
  }
}
