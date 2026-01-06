package org.example;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


//5(a) Stworzyć adnotację @Dokumentuj dostępną wyłącznie przy klasach. Adnotacja powinna zawierać dane o zasięgu
//elementów, które mają być dokumentowane (np. dokumentować wyłącznie elementy publiczne oraz pakietowe
//(@Dokumentuj({"publiczne","pakietowe"}))).
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Dokumentuj {

    String[] value();

}
