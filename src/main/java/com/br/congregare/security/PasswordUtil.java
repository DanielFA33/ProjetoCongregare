/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.br.congregare.security;

/**
 *
 * @author atdan
 */


public class PasswordUtil {

    private PasswordUtil() {
    }

    public static boolean check(String senhaDigitada, String senhaSalva) {
        if (senhaDigitada == null || senhaSalva == null) {
            return false;
        }
        return senhaDigitada.equals(senhaSalva);
    }
}
