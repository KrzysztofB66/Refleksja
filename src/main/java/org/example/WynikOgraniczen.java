package org.example;

public class WynikOgraniczen {
    boolean czyDostep;
    String rodzajDostepu;
    WynikOgraniczen(boolean czyDostep, String rodzajDostepu) {
        this.czyDostep = czyDostep;
        this.rodzajDostepu = rodzajDostepu;
    }

    public String getRodzajDostepu() {
        return rodzajDostepu;
    }

    public boolean getCzyDostep() {
        return czyDostep;
    }
}
