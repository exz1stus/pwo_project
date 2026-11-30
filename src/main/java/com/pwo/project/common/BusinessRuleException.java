package com.pwo.project.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author exz1stus
 */


/*
    Poważnych naruszeń nie ma: warstwy są rozdzielone, encja nie wychodzi poza serwis, wszystkie zależności idą przez konstruktor, a moduł wypożyczeń zna tylko BookCatalog. Prowadzący może się jednak przyczepić do kilku drobniejszych rzeczy. Poniżej od najważniejszej.

    1. @ResponseStatus na wyjątkach (SRP / DIP) – warto poprawić

    @ResponseStatus(HttpStatus.CONFLICT)
    public class BusinessRuleException extends RuntimeException
    - Problem: wyjątek rzucany w warstwie serwisu zależy od adnotacji webowej. Warstwa biznesowa „wie” o HTTP, choć to warstwa web powinna tłumaczyć wyjątki na kody.
    - Dlaczego tak jest: to tymczasowe rozwiązanie, żeby aplikacja działała bez handlera Osoby B.
    - Poprawka: gdy Osoba B doda GlobalExceptionHandler, usunąć @ResponseStatus z obu klas. Najlepiej, żeby zrobiła to w swoim PR-ze.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
