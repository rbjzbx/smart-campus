package io.sxw.admin.util;

public class Masker {
    public static String phone(String p){
        if(p==null||p.length()<7) return p==null?"":p;
        return p.substring(0,3)+"****"+p.substring(p.length()-4);
    }
}