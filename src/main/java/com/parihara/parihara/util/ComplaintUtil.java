package com.parihara.parihara.util;

import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class ComplaintUtil {
    Random random = new Random();

    public String generateId(){
        String prefix= "CI-";
        int randomNumber = random.nextInt(100000);
        String formattedNumber = String.format("%05d", randomNumber);
        return prefix+formattedNumber;
    }
}
