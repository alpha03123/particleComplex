package com.example.particlecomplex;

public class Utils {

    // 将数值四舍五入到3位小数
    public static double roundToThreeDecimalPlaces(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
