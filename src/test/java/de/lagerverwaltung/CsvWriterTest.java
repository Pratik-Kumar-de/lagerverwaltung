package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.lagerverwaltung.service.CsvWriter;
import java.util.List;
import org.junit.jupiter.api.Test;

class CsvWriterTest {

    @Test
    void separatorAndQuotesDoNotBreakColumns() {
        assertEquals("\"Schraube; 4 \"\"lang\"\"\";5", row("Schraube; 4 \"lang\"", 5));
    }

    @Test
    void formulaIsNotExecutedByExcel() {
        assertEquals("'=1+1;-5", row("=1+1", -5));
    }

    @Test
    void startsWithBomForUmlauts() {
        assertEquals('\uFEFF', CsvWriter.write(List.of("Name"), List.of()).charAt(0));
    }

    // nur die Datenzeile ohne Kopf
    private String row(Object... values) {
        return CsvWriter.write(List.of("a", "b"), List.of(List.of(values))).split("\r\n")[1];
    }
}
