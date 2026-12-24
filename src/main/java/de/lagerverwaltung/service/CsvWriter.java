package de.lagerverwaltung.service;

import java.util.List;
import java.util.stream.Collectors;

// CSV selbst geschrieben, dafür brauche ich keine Bibliothek
public final class CsvWriter {

    // deutsches Excel erwartet Semikolon, nicht Komma
    private static final String SEPARATOR = ";";
    // BOM am Anfang, sonst zeigt Excel kaputte Umlaute
    private static final String BOM = "\uFEFF";

    private CsvWriter() {
    }

    public static String write(List<String> header, List<List<Object>> rows) {
        StringBuilder csv = new StringBuilder(BOM);
        csv.append(String.join(SEPARATOR, header)).append("\r\n");
        for (List<Object> row : rows) {
            csv.append(row.stream().map(CsvWriter::cell).collect(Collectors.joining(SEPARATOR))).append("\r\n");
        }
        return csv.toString();
    }

    private static String cell(Object value) {
        String text = String.valueOf(value);
        // sonst führt Excel einen Namen wie =1+1 als Formel aus
        if (value instanceof String && !text.isEmpty() && "=+-@\t\r".indexOf(text.charAt(0)) >= 0) {
            text = "'" + text;
        }
        // in Anführungszeichen, sonst verrutschen die Spalten
        if (text.contains(SEPARATOR) || text.contains("\"") || text.contains("\n") || text.contains("\r")) {
            text = "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
