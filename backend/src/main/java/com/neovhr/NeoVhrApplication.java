package com.neovhr;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@MapperScan("com.neovhr.mapper")
@EnableMethodSecurity
public class NeoVhrApplication {
  public static void main(String[] args) {
    SpringApplication.run(NeoVhrApplication.class, args);
  }
}
