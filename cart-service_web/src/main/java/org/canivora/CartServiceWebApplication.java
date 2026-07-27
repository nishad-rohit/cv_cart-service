package org.canivora;
import org.springframework.boot.SpringApplication;
import org.springframework.scheduling.annotation.Async;

@Async
    public class CartServiceWebApplication extends CommonUtilsApplication{
    public static void main(String[] args) {
        SpringApplication.run(CommonUtilsApplication.class, args);
     }
}