package org.example;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.sql.SQLOutput;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static WynikOgraniczen sprawdzOgraniczenia(int modifikator, boolean publiczne, boolean pakietowe, boolean prywatne, boolean chronione){
        if(Modifier.isPublic(modifikator) && publiczne){
            return new WynikOgraniczen(true, "public");
        }
        if(Modifier.isPrivate(modifikator) && prywatne){
            return new WynikOgraniczen(true, "private");
        }
        if(Modifier.isProtected(modifikator) && chronione){
            return new WynikOgraniczen(true, "protected");
        }
        if(!Modifier.isPublic(modifikator) && !Modifier.isPrivate(modifikator) && !Modifier.isProtected(modifikator) && pakietowe){
            return new WynikOgraniczen(true, "");
        }
        return new WynikOgraniczen(false, "");
    }
    public static void generujDokumentacje(Class<?> klasa){
        System.out.println("<html><body>");
        System.out.println("<h1>Dokumentacja klasy " + klasa.getSimpleName() + "</h1>" );

        System.out.println("<h1>Pola</h1>");
        for(Field pole : klasa.getDeclaredFields()){
            System.out.println("<p>" + pole.getType().getSimpleName() + " " + pole.getName() + "</p>");
        }
        //sprawdzanie adnotacji czy public, private, itp.
        boolean publiczne = false;
        boolean pakietowe = false;
        boolean prywatne = false;
        boolean chronione = false;

        Dokumentuj ograniczenia = klasa.getAnnotation(Dokumentuj.class);
        for(String ograniczenie : ograniczenia.value()){
            if(ograniczenie.equals("publiczne")){
                publiczne = true;
            }
            if(ograniczenie.equals("pakietowe")){
                pakietowe = true;
            }
            if(ograniczenie.equals("prywatne")){
                prywatne = true;
            }
            if(ograniczenie.equals("chronione")){
                chronione = true;
            }
        }

        System.out.println("<h1>Konstruktory</h1>");
        for(Constructor<?> kontruktor : klasa.getDeclaredConstructors()){
            WynikOgraniczen dostep = sprawdzOgraniczenia(kontruktor.getModifiers(), publiczne, pakietowe, prywatne, chronione);
            if(dostep.czyDostep){
                System.out.println("<p>" + dostep.rodzajDostepu + " " + kontruktor + "</p>");
            }
        }

        System.out.println("<h1>Metody</h1>");

        for(Method metoda : klasa.getDeclaredMethods()){
            WynikOgraniczen dostep = sprawdzOgraniczenia(metoda.getModifiers(), publiczne, pakietowe, prywatne, chronione);
            if(dostep.czyDostep){
                System.out.println("<p>" + dostep.rodzajDostepu + " " + metoda.getReturnType().getSimpleName() + " " + metoda.getName() + "</p>");
            }
        }

        System.out.println("</body></html>");

    }


    public static void main(String[] args) {
        Class<?> klasa = Osoba.class;
        //1. Wypisać nazwy klas i nazwy pól tych klas, które nie są prywatne.
        System.out.println("Nazwa klasy: " + klasa.getSimpleName());

        Field[] polaLista = klasa.getDeclaredFields();

        System.out.println("Nazwy pól nie prywatnych.");
        for (Field pole : polaLista){
            if(!Modifier.isPrivate(pole.getModifiers())){
                System.out.println(pole.getName());
            }
        }

        //2. Sprawdzić czy dana klasa ma konstruktor pusty i konstruktor kanoniczny. Wypisać braki. Kolejność argumentów kon
        //struktora kanonicznego musi być zgodna z kolejnością wprowadzania pól. Pamiętać o kontroli zgodności typu pola
        //i typu argumentu konstruktora.
        Constructor<?>[] konstruktoryLista = klasa.getDeclaredConstructors();
        Field[] pola = klasa.getDeclaredFields();

        boolean jestPustyKonstruktor = false;
        boolean jestKanonKonstruktor = false;

        for(Constructor<?> c : konstruktoryLista){
            if(c.getParameterCount() == 0){
                jestPustyKonstruktor = true;
            }

            if(c.getParameterCount() == pola.length){
                Class<?>[] typyParamKonstruktora = c.getParameterTypes();
                boolean zgodneTypy = true;

                for(int i = 0; i < pola.length; i++){
                    if(!pola[i].getType().equals(typyParamKonstruktora[i])){
                        zgodneTypy = false;
                        break;
                    }
                }
                if(zgodneTypy == true){
                    jestKanonKonstruktor = true;
                }
            }
        }
        if(!jestKanonKonstruktor){
            System.out.println("Brak konstruktora kanonicznego!!");
        }

        if(jestKanonKonstruktor){
            System.out.println("Jest konstruktor kanoniczny!");
        }

        if(!jestPustyKonstruktor){
            System.out.println("Brak konstruktora pustego!!");
        }

        if(jestPustyKonstruktor){
            System.out.println("Jest pusty konstruktor!");
        }

        //3. Sprawdzić czy dana klasa ma wszystkie gettery. Wypisać braki. Przyjmujemy, że nazwą gettera jest nazwa pola z za
        //mienioną pierwszą literą na wielką oraz przedrostkiem get. Pamiętać o poprawnej sygnaturze getterów.
        for(Field pole : pola) {
            String nazwaPola = pole.getName();
            String nazwaGettera = "get" + Character.toUpperCase(nazwaPola.charAt(0)) + nazwaPola.substring(1);
            Method[] metody = klasa.getMethods();
            boolean jestGetter = false;
            for (Method metoda : metody) {
                if (metoda.getName().equals(nazwaGettera)) {
                    System.out.println("Jest getter " + metoda.getName());
                    jestGetter = true;
                    break;
                }
            }
            if (!jestGetter) {
                System.out.println("Brakuje gettera " + nazwaGettera);
            }
        }

        //4. Sprawdzić czy dana klasa ma wszystkie settery. Wypisać braki. Przyjmujemy, że nazwą settera jest nazwa pola z za
        //mienioną pierwszą literą na wielką oraz przedrostkiem set. Pamiętać o poprawnej sygnaturze setterów.
        for(Field pole : pola){
            String nazwaPola = pole.getName();
            String nazwaSettera = "set" + Character.toUpperCase(nazwaPola.charAt(0)) + nazwaPola.substring(1);
            Method[] metody = klasa.getMethods();
            boolean jestSetter = false;
            for(Method metoda : metody){
                if(metoda.getName().equals(nazwaSettera)){
                    System.out.println("Jest setter " + metoda.getName());
                    jestSetter = true;
                    break;
                }
            }
            if (!jestSetter){
                System.out.println("Brakuje settera " + nazwaSettera);
            }
        }

        //5. Generator dokumentacji w formacie HTML
        //Wygenerowana dokumentacja musi zawierać nazwę klasy, listę pól klasy, listę konstruktorów oraz listę metod (jeśli
        //w danej klasie występują)

        //5(b) Napisać aplikację, która wygeneruje dokumentację uwzględniającą na podstawie adnotacji, które elementy powinny
        //znaleźć się w dokumentacji.
        //UWAGA: dane o wszystkich polach klasy powinny znaleźć się w dokumentacji niezależnie od opcji adnotacji.
        //5(c) Stworzyć przykładową klasę zawierającą elementy dokumentowalne i niedokumentowalne i wygenerować dla niej
        //dokumentację.
        System.out.println();
        System.out.println("Dokumentacja klasy");
        System.out.println();
        generujDokumentacje(Osoba.class);



        Class<?> kalsaSamochod = Samochod.class;
        String modKlasyS = "";
        if(Modifier.isPublic(kalsaSamochod.getModifiers())){
            modKlasyS = "public ";
        }
        System.out.println(modKlasyS + "class " + kalsaSamochod.getSimpleName() + " {");

        Field[] polaS = kalsaSamochod.getDeclaredFields();
        // For dla pól
        for(Field pole : polaS){
            int modPole = pole.getModifiers();
            String modyfikator = "";
            if (Modifier.isPublic(modPole)){
                modyfikator += "public ";
            }
            if (Modifier.isPrivate(modPole)){
                modyfikator += "private ";
            }
            if (Modifier.isProtected(modPole)){
                modyfikator += "protected ";
            }
            if (Modifier.isStatic(modPole)){
                modyfikator += "static ";
            }
            if (Modifier.isFinal(modPole)){
                modyfikator += "final ";
            }

            System.out.println( modyfikator + pole.getType().getSimpleName() + " " +pole.getName() + ";");
        }

        //Pusty konstruktor
        System.out.println(kalsaSamochod.getSimpleName() + "()" +"{}");

        //Konstruktor kanoniczny
        String budArg = "";
        int i = 0;
        for(Field pole : polaS){
            i++;
            String typ = pole.getType().getSimpleName();
            budArg += typ + " " + pole.getName();
            if(i < polaS.length){
                budArg += ", ";
            }
        }
        System.out.println(klasa.getSimpleName() + "(" + budArg + ")"+ "{");

        for(Field pole : polaS){
            System.out.println("this." + pole.getName() + " = " + pole.getName() + ";");
        }
        System.out.println("}");

        //Gettery
        for(Field pole : polaS){
            String nazwa = pole.getName();
            System.out.println("public " + pole.getType().getSimpleName() + " get" + Character.toUpperCase(nazwa.charAt(0)) + nazwa.substring(1) + "(){");
            System.out.println("return this." + nazwa +";");
            System.out.println("}");
            System.out.println();
        }
        //Settery
        for (Field pole : polaS){
            String nazwa = pole.getName();
            System.out.println("public void " + "set" + Character.toUpperCase(nazwa.charAt(0)) + nazwa.substring(1) + "(" + pole.getType().getSimpleName() + " "+ nazwa + ")" + "{");
            System.out.println("this." + nazwa + " = " + nazwa +  ";");
            System.out.println("}");
            System.out.println();
        }

        //toString
        System.out.println("@Override");
        System.out.println("poblic String toString(){");
        String strBud = "";
        i = 0;
        for(Field pole : polaS){
            i++;
            String nazwa = pole.getName();
            strBud += " \"" + nazwa + " = \" + " + nazwa;
            if(i == polaS.length){
                strBud += ";";
            }
        }
        System.out.println("return" +  strBud);
        System.out.println("}");
    }





}