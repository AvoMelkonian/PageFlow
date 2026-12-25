package com.pageflow.dsl.semantic;

import java.io.PrintStream;
import java.util.List;

/** Prints semantic diagnostics as a stable, copyable fixed-width table. */
public final class ErrorTablePrinter {
    private ErrorTablePrinter() { }

    /** Prints all diagnostics and their total count. */
    public static void print(DiagnosticCollector collector, PrintStream out) {
        List<Diagnostic> ds = collector.diagnostics();
        if (ds.isEmpty()) {
            out.println("No semantic errors");
            return;
        }
        out.printf("%-10s | %-4s | %-3s | %s%n", "Code", "Line", "Col", "Message");
        out.println("-----------+------+-----+------------------------------");
        for (Diagnostic d : ds)
            out.printf("%-10s | %-4d | %-3d | %s%n", d.code(), d.line(), d.column(), d.message());
        out.println("Total: " + ds.size());
    }

    /** Returns the table as plain text. */
    public static String format(DiagnosticCollector collector) {
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        print(collector, new PrintStream(bytes));
        return bytes.toString(java.nio.charset.StandardCharsets.UTF_8);
    }
}
