package com.juaracoding.Utils;

public class Utils {
    public void delay(int seconds) {
        try {
            Thread.sleep(seconds * 3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
