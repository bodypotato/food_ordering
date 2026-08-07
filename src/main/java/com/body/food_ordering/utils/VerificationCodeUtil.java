package com.body.food_ordering.utils;


import lombok.Data;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Random;

@Component
@Data
public class VerificationCodeUtil {


    public static String generateCode(){
        SecureRandom random = new SecureRandom();
        return String.valueOf(random.nextInt(900000)+100000);
    }
}
