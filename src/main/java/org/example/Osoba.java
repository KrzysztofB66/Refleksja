package org.example;

@Dokumentuj({"publiczne", "pakietowe"})
public class Osoba {
    String imie;
    private int wiek;

    public Osoba(){} // pusty konstruktor

    public Osoba(String imie, int wiek){
        this.imie = imie;
        this.wiek = wiek;
        System.out.println("Stworzono osobę");
    }

    public String getImie(){
        return this.imie;
    }

    public int getWiek(){
        return this.wiek;
    }

    public void setImie(String imie){
        this.imie = imie;
        System.out.println("Zmieniono imię");
    }

    private int prywatnaMetoda(){
        return -1;
    }

    //celowo brak drugiego setera
}
