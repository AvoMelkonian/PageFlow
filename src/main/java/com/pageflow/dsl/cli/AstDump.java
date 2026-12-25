package com.pageflow.dsl.cli;

import com.pageflow.dsl.ast.*;
import com.pageflow.dsl.frontend.ParserFacade;
import com.pageflow.dsl.symtab.SymbolTableBuilder;

import java.nio.file.*;

public final class AstDump {
    private AstDump() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: AstDump <file.dsl>");
            System.exit(2);
        }
        var parsed = ParserFacade.parse(Files.readString(Path.of(args[0])));
        if (!parsed.syntaxIssues().isEmpty()) {
            parsed.syntaxIssues().forEach(x -> System.err.println(x.line() + ":" + x.column() + ": " + x.message()));
            System.exit(1);
        }
        AstBuilder builder = new AstBuilder();
        Ast.Program program = builder.build(parsed.parseTree());
        builder.problems().forEach(System.err::println);
        System.out.print(new AstPrinter().print(program));
        System.out.println("--- SYMBOLS ---");
        System.out.print(new SymbolTableBuilder().build(program).dump());
    }
}
