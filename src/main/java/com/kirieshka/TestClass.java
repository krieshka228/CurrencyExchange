package com.kirieshka;

public class TestClass {
    public static int x = 1;
    public static String  str;
    public String  testReturn()
    {
        str = "Hello" + x;
        x = x * 2;
        return str;
    }
}
