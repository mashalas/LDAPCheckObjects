/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.example.ldapcheckobjects;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;

/**
 *
 * @author mashalas_aa
 */

public class LDAPCheckObjects {
    public final static String FILE_COLUMNS_SEPARATOR = ":";
    public final static String FILE_COMMENT_BEGIN = "#";
    public final static Boolean FILE_CONTAINS_HEADER = false;
    
    /**
     * Установить соединение с ldap-каталогом
     * @param url адрес ldap-каталога, например: ldap://example.com:389
     * @param username имя пользователя под которым будем авторизовываться в домене
     * @param password пароль доменного пользователя
     * @return объект класса DirContext
     * @throws NamingException 
     */
    public static DirContext connect(String url, String username, String password) throws NamingException {
        Hashtable env = new Hashtable();
        env.put("com.sun.jndi.ldap.read.timeout", "5000");
        env.put("com.sun.jndi.ldap.connect.timeout", "5000");
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, url); //ldap://example.com:389
        if (username.length() > 0) {
            //подключение к ldap с указанными логином/паролем
            env.put(Context.SECURITY_AUTHENTICATION, "simple");
            //env.put(Context.SECURITY_PRINCIPAL, "cn=S. User, ou=NewHires, o=JNDITutorial");
            //env.put(Context.SECURITY_PRINCIPAL, "cn=Joe Simms,ou=Users,dc=baeldung,dc=com");
            env.put(Context.SECURITY_PRINCIPAL, username);
            env.put(Context.SECURITY_CREDENTIALS, password);
        }
        else {
            //отсутствие аутентификации (анонимный бинд)
            env.put(Context.SECURITY_AUTHENTICATION, "none");
        }
        DirContext ctx = new InitialDirContext(env);
        return ctx;
    }
    
    /**
     * Искать в ldap-каталоге объект(ы) по значению атрибута
     * @param ctx подключение к ldap-каталогу полученное из метода connect
     * @param ldapSearchBase корневой уровень иерархии, начиная с которого выполнять поиск, например, OU=ORGSTRUCT,DC=EXAMPLE,DC=COM
     * @param objectClass объекты какого класса искать, например, одно из: user, person, server, printer и т.д.
     * @param seekAttrName имя атрибута поиска, например: name, employeeID и т.д.
     * @param seekAttrValue значение атрибута поиска
     * @param returnAttrName значения каких атрибутов возвращать. Если пустая строка - вернуть common name (CN)
     * @return массив строк со значениями из returnAttrName (или массив CN, если returnAttrName - пустая строка)
     * @throws NamingException 
     */
    public static String[] search(DirContext ctx, String ldapSearchBase, String objectClass, String seekAttrName, String seekAttrValue, String returnAttrName) throws NamingException {
        //String searchFilter = "(&(objectClass=user)(employeeID=1234567))";
        String searchFilter = "(&(objectClass=" + objectClass + ")(" + seekAttrName + "=" + seekAttrValue + "))";
        SearchControls searchControls = new SearchControls();
        searchControls.setSearchScope(SearchControls.SUBTREE_SCOPE);
        NamingEnumeration<SearchResult> results = ctx.search(ldapSearchBase, searchFilter, searchControls);
        ArrayList<String> found = new ArrayList<>();
        
        while (results.hasMoreElements()) {
            // Each item is a SearchResult object
            SearchResult match = (SearchResult) results.nextElement();
            
            if (Tools.isBlankString(returnAttrName)) {
                //не указано имя атрибута, значение которого надо получить - вернуть полный путь к объекту (common name)
                found.add(match.getName());
            }
            else {
                //получить значение атрибута, имя которого указано в переменной returnAttrName
                Attributes attrs = match.getAttributes();
                found.add(
                        Tools.removePrefixFromString(attrs.get(returnAttrName).toString(), returnAttrName + ": ")
                );
            }
        }
        return found.toArray(new String[0]);
    }
    
    /**
     * Справка об использовании программы
     */
    public static void help() {
        System.out.println("  LDAPCheckObjects");
        System.out.println("The program is designed to verify the existence of objects in the ldap directory (in ActiveDirectory).");
        System.out.println("The list of objects is listed in the file passed as a parameter.");
        System.out.println("The columns of the file are separated by the symbol " + FILE_COLUMNS_SEPARATOR + ". A line starting with " + FILE_COMMENT_BEGIN + " is a comment.");
        System.out.println("If the list of objects whose existence needs to be checked is specified in the file users.txt . Objects existing in the ldap directory are saved to a file users__found.txt objects that do not exist in the ldap directory are saved to a file users__not_found.txt .");
        System.out.println("The connection parameters to the ldap directory are set in the environment variables, which are divided into mandatory and optional.");        
        System.out.println("");
        System.out.println("Required variables:");
        System.out.println("  * ldap_url             URL of domain controller, for example: ldap://example.com:389");
        System.out.println("  * ldap_user            user name");
        System.out.println("  * ldap_search_base     in which container should the search be performed, for example: OU=ORGSTRUCT,DC=EXAMPLE,DC=COM");
        System.out.println("  * ldap_object_class    object class's name, for example: user, person, server, etc.");
        System.out.println("  * ldap_seek_attr       seek by this ldap-attribute");
        System.out.println("");
        System.out.println("Optional variables:");
        System.out.println("  * ldap_password        user password");
        System.out.println("  * ldap_get_attr        return this ldapt-attribute or CN if not defined");
        System.out.println("  * file_column_number   column number in file with attribute value. If omitted, the column is zero (numbering columns from zero).");
    }
    
    public static void main(String[] args) {
        String ldap_url = System.getenv("ldap_url");
        String ldap_user = System.getenv("ldap_user");
        String ldap_password = Tools.getEnvOrDefault("ldap_password", "");
        String ldap_search_base = System.getenv("ldap_search_base");
        String ldap_object_class = System.getenv("ldap_object_class");
        String ldap_seek_attr = System.getenv("ldap_seek_attr");
        String ldap_get_attr = System.getenv("ldap_get_attr");
        String file_column_number__str = Tools.getEnvOrDefault("file_column_number", "0");
        int file_column_number = Integer.valueOf(file_column_number__str);
        String filename;
        if (args.length == 0) {
            // не передан параметр с именем файла
            System.out.println("ERROR!!! Input file is not specified.");
            help();
            return;
        }
        else {
            filename = args[0];
        }
        java.nio.file.Path path = java.nio.file.Paths.get(filename);
        if (!java.nio.file.Files.exists(path)) {
            //файл указан, но такого файла не существует
            System.out.printf("ERROR!!! Specified file '%s' not found.\n", filename);
            return;
        }
        if (
                Tools.isBlankString(ldap_url) ||
                Tools.isBlankString(ldap_user) ||
                Tools.isBlankString(ldap_search_base) ||
                Tools.isBlankString(ldap_object_class) ||
                Tools.isBlankString(ldap_seek_attr) ||
                1 == 2
        ) {
            //не все переменные среды установлены
            System.out.println("ERROR!!! Not enought environment variables");
            return;
        }
        
        ReadTable rt = new ReadTable();
        rt.read(filename, LDAPCheckObjects.FILE_COMMENT_BEGIN, LDAPCheckObjects.FILE_COLUMNS_SEPARATOR, LDAPCheckObjects.FILE_CONTAINS_HEADER);
        //rt.print("users", "\t");
        
        String filename__found = Tools.addFileSuffix(filename, "__found");
        String filename__not_found = Tools.addFileSuffix(filename, "__not_found");    
        try {
            DirContext ctx = connect(ldap_url, ldap_user, ldap_password); //подключение к ActiveDirectory 
            FileWriter writer__found = new FileWriter(filename__found);
            FileWriter writer__not_found = new FileWriter(filename__not_found);
            
            for (int i=0; i<rt.getRowsCount(); i++) {
                final String value = rt.get(i, file_column_number); //значение ldap-атрибута по которому искать в ActiveDirectory
                //final String description = ifnull(rt.get(i, -1), "");
                final String description = rt.joinRow(i, " ", file_column_number);
                System.out.print(String.valueOf(i+1) + "/" + String.valueOf(rt.getRowsCount()) + "\t" + value + " " + description);
                String[] searchResults = search(
                    ctx, 
                    ldap_search_base,
                    ldap_object_class,
                    ldap_seek_attr,
                    value,
                    ldap_get_attr
                ); //поиск записи по атрибуту
                if (searchResults.length == 0) {
                    //запись в ActiveDirectory не найдена
                    System.out.println(" not found");
                    writer__not_found.write(value + "\t" + description + "\n");
                }
                else {
                    //найдена 1 или более записей
                    System.out.println(" found " + String.valueOf(searchResults.length) + " record(s)");
                    String seeked = value + "\t" + description;
                    String spaces = Tools.symbols2spaces(seeked);
                    for (int k=0; k<searchResults.length; k++) {
                        if (k == 0)
                            writer__found.write(seeked);
                        else
                            writer__found.write(spaces);
                        writer__found.write("\t=>\t" + searchResults[k] + "\n");
                    }
                }
            }
            writer__found.close();
            writer__not_found.close();
            ctx.close();
        } catch (NamingException | IOException ex) {
            //ex.printStackTrace();
            Logger.getLogger(LDAPCheckObjects.class.getName()).log(Level.SEVERE, null, ex);            
        }
        //ex.printStackTrace();
        
    }
}
