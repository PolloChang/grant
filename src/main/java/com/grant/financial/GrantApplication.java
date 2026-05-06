package com.grant.financial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 提供 GrantApplication 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@SpringBootApplication
public class GrantApplication extends SpringBootServletInitializer {

  @Override
  protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
    return application.sources(GrantApplication.class);
  }

  /**
   * 執行 main 操作。
   *
   * @param args 相關的 args 參數
   */
  public static void main(String[] args) {
    SpringApplication.run(GrantApplication.class, args);
  }
}
