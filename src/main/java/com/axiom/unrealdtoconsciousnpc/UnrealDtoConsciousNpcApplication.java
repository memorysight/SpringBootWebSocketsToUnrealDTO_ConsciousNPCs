package com.axiom.unrealdtoconsciousnpc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;



@SpringBootApplication
public class UnrealDtoConsciousNpcApplication {



    public static void main(String[] args) {

//        System.out.println(
//                "OPENAI_API_KEY available: " +
//                        (System.getenv("OPENAI_API_KEY") != null
//                                && !System.getenv("OPENAI_API_KEY").isBlank())
//        );

        SpringApplication.run(UnrealDtoConsciousNpcApplication.class, args);
    }

}
