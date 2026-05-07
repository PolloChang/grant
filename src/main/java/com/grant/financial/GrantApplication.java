package com.grant.financial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/** 財務系統應用程式進入點。 */
@SpringBootApplication
public class GrantApplication extends SpringBootServletInitializer {

  /**
   * 設定 Spring 應用程式建構器。
   *
   * @param application Spring 應用程式建構器
   * @return 設定後的 Spring 應用程式建構器
   */
  @Override
  protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
    return application.sources(GrantApplication.class);
  }

  /**
   * 應用程式主程式。
   *
   * @param args 執行時傳入的參數
   */
  public static void main(String[] args) {
    SpringApplication.run(GrantApplication.class, args);
  }
}
