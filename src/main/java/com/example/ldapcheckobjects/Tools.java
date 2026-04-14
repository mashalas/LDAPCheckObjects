/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.ldapcheckobjects;

/**
 *
 * @author mashalas_aa
 */
public class Tools {
    
    /**
     * Если строка s начинается с последовательности prefix, то вернуть строку с без этой последовательности
     * @param s строка, в которой надо удалить "префикс"
     * @param prefix "префикс", который может находиться в начале строки и который надо удалить
     * @return строка без "префикса", если она начинается с префикса или исходная строка в остальных случаях
     */
    public static String removePrefixFromString(String s, String prefix) {
        if (s.startsWith(prefix))
            return s.substring(prefix.length());
        return s;
    }
    
    /**
     * Добавить перед первой точкой в имени файла некоторую строку (file1.tar.gz => file1_backup.tar.gz)
     * @param filename короткое или полное (с каталогами) имя файла
     * @param suffix строка, которую добавить в качестве суффикса к имени файла перед первым расширением (перед первой точкой)
     * @return короткое или полное (с каталогами) имя файла с добвленным "суффиксом"
     */
    public static String addFileSuffix(String filename, String suffix) {
        // /dir/file1.tar.gz => /dir/file1_suffix.tar.gz
        int i = filename.length();
        char ch;
        int dotPosition = -1;
        while (i > 0) {
            i--;
            ch = filename.charAt(i);
            if (ch == '.') {
                //точка отделяющая расширение от непосредственно имени
                // /d1/f1.txt
                // 0123456789
                dotPosition = i;
            }
            if (ch == '/' || ch == '\\')
                //закончилось имя файла, дальше будет имя каталога
                break;
        }
        if (dotPosition < 0)
            return filename + suffix;
        return filename.substring(0, dotPosition) + suffix + filename.substring(dotPosition);
    }
    
    /**
     * Получить значение переменной среды, если такая переменная среды определена или вернуть значение по умолчанию
     * @param name имя переменной среды
     * @param defaultValue значение по умолчанию, которое возвращать, если переменная среды не задана
     * @return значение переменной среды или значение по умолчанию
     */
    public static String getEnvOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null)
            return defaultValue;
        return value;
    }
    
    /** Является ли строка "пустой". "Пустой" считается строка которая:
     *  является null;
     *  нулевой длины;
     *  содержит только пробелы, табуляции, переводы строк.
     * @param s     проверяемая строка
     * @return      является ли строка пустой
     */
    public static Boolean isBlankString(String s) {
        final String BLANK_SYMBOLS = " \t\r\n";
        if (s == null)
            return true;
        if (s.length() == 0)
            return true;
        char ch;
        int i;
        for (i=0; i<s.length(); i++) {
            ch = s.charAt(i);
            if (BLANK_SYMBOLS.indexOf(ch) >= 0)
                continue;
            /*if (ch == ' ')
                continue;
            if (ch == '\t')
                continue;
            if (ch == '\n')
                continue;
            if (ch == '\r')
                continue;*/
            return false;
        }
        return true;
    }
    
    /**
     * Если строка определена (не является null), то вернуть эту же строку.
     * Если строка не определена (является null), то вернуть другую предопределённую строку.
     * @param s             строка, которую проверить на null
     * @param valueIfNull   что возвращать, если строка всё же является null
     * @return              исходная строка, если она не null или valueIfNull если переданная строка - null
     */
    public static String ifnull(String s, String valueIfNull) {
        if (s == null)
            return valueIfNull;
        return s;
    }
    
    /**
     * Заменить непробельные символы (буквы, цифры и т.д.) на пробелы.
     * Остаются без изменений: пробелы, табуляции, переводы строк
     * @param s     исходная строка в которой заменить непробельные символы
     * @return      строка после замены непробельных символов на пробелы
     */
    public static String symbols2spaces(String s) {
        StringBuilder sb = new StringBuilder();
        char ch;
        for (int i=0; i<s.length(); i++) {
            ch = s.charAt(i);
            if (ch != ' ' && ch != '\t' && ch != '\r' && ch != '\n')
                ch = ' ';
            sb.append(ch);
        }
        return sb.toString();
    }
    
}
