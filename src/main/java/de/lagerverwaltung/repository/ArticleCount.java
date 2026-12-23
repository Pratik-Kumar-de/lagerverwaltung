package de.lagerverwaltung.repository;

// eine Ergebniszeile der ABC-Abfrage
public interface ArticleCount {

    String getSku();

    String getName();

    long getOrderLines();
}
