package com.pageflow.dsl;

import com.pageflow.dsl.ast.Ast;
import com.pageflow.dsl.ast.AstBuilder;
import com.pageflow.dsl.codegen.HtmlEmitter;
import com.pageflow.dsl.codegen.PhpEmitter;
import com.pageflow.dsl.frontend.ParserFacade;
import com.pageflow.dsl.frontend.SyntaxErrorListener;
import com.pageflow.dsl.navigation.GraphvizExporter;
import com.pageflow.dsl.navigation.NavigationPass;
import com.pageflow.dsl.semantic.AnalysisContext;
import com.pageflow.dsl.semantic.Diagnostic;
import com.pageflow.dsl.semantic.DiagnosticCollector;
import com.pageflow.dsl.semantic.ErrorTablePrinter;
import com.pageflow.dsl.semantic.SemanticAnalyzer;

import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Command-line entry point for parsing, semantic checking, and code generation. */
public final class Main {
    private Main() { }

    /** Runs the command-line pipeline and returns the process status. */
    public static int run(String[] args, PrintStream out, PrintStream err) {
        Arguments options;
        try { options = Arguments.parse(args); }
        catch (IllegalArgumentException exception) { err.println(exception.getMessage()); return 2; }

        try {
            String source = Files.readString(options.input());
            ParserFacade.ParseResult parsed = ParserFacade.parse(source);
            DiagnosticCollector diagnostics = new DiagnosticCollector();
            for (SyntaxErrorListener.SyntaxIssue issue : parsed.syntaxIssues())
                diagnostics.add(Diagnostic.error("S001", issue.message(), issue.line(), issue.column(), "Parser"));
            if (!parsed.syntaxIssues().isEmpty()) {
                ErrorTablePrinter.print(diagnostics, err);
                return 1;
            }

            AstBuilder builder = new AstBuilder();
            Ast.Program program = builder.build(parsed.parseTree());
            for (String problem : builder.problems())
                diagnostics.error("S002", problem, 1, 0, "AstBuilder");
            AnalysisContext context = new SemanticAnalyzer().analyze(program).context();
            for (Diagnostic diagnostic : context.diagnostics().diagnostics()) diagnostics.add(diagnostic);
            program.declarations().stream().filter(Ast.PageDecl.class::isInstance).map(Ast.PageDecl.class::cast)
                    .filter(page -> page.name().equalsIgnoreCase("SignIn") && page.requiredRole() != null)
                    .forEach(page -> diagnostics.error("CG-001", "SignIn page must not require a role", page.line(), page.column(), "CodegenValidation"));
            if (diagnostics.size() > 0) {
                ErrorTablePrinter.print(diagnostics, err);
                return 1;
            }
            if (options.checkOnly()) {
                ErrorTablePrinter.print(diagnostics, out);
                return 0;
            }

            Files.createDirectories(options.output());
            List<Ast.PageDecl> pages = program.declarations().stream().filter(Ast.PageDecl.class::isInstance).map(Ast.PageDecl.class::cast).toList();
            List<Ast.ControllerDecl> controllers = program.declarations().stream().filter(Ast.ControllerDecl.class::isInstance).map(Ast.ControllerDecl.class::cast).toList();
            List<Ast.FuncDecl> functions = program.declarations().stream().filter(Ast.FuncDecl.class::isInstance).map(Ast.FuncDecl.class::cast).toList();
            List<String> roles = program.declarations().stream().filter(Ast.RoleDecl.class::isInstance)
                    .map(d -> ((Ast.RoleDecl) d).name()).toList();
            String signInUrl = pages.stream().filter(p -> p.name().equalsIgnoreCase("SignIn")).map(p -> "/" + p.name().toLowerCase(java.util.Locale.ROOT)).findFirst().orElse("/SignIn");
            new HtmlEmitter(context).emitAll(pages, options.output().resolve("views"), signInUrl);
            new PhpEmitter(context).emitAll(controllers, functions, roles, options.output());
            if (options.graph()) {
                NavigationPass.Result navigation = new NavigationPass().run(program);
                new GraphvizExporter().write(navigation, options.output().resolve("nav.dot"));
                navigation.warnings().forEach(err::println);
            }
            return 0;
        } catch (Exception exception) {
            err.println("PageFlow: " + exception.getMessage());
            return 1;
        }
    }

    /** Starts the CLI process. */
    public static void main(String[] args) { System.exit(run(args, System.out, System.err)); }

    private record Arguments(Path input, Path output, boolean graph, boolean checkOnly) {
        static Arguments parse(String[] args) {
            Path input = null, output = null;
            boolean graph = false, checkOnly = false;
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--graph" -> graph = true;
                    case "--check-only" -> checkOnly = true;
                    case "-o" -> {
                        if (++i >= args.length) throw new IllegalArgumentException("Missing output directory after -o");
                        output = Path.of(args[i]);
                    }
                    default -> {
                        if (args[i].startsWith("-")) throw new IllegalArgumentException("Unknown option: " + args[i]);
                        if (input != null) throw new IllegalArgumentException("Only one input DSL file may be provided");
                        input = Path.of(args[i]);
                    }
                }
            }
            if (input == null) throw new IllegalArgumentException("Usage: java -jar <jar> <input.dsl> -o <outputDir> [--graph] [--check-only]");
            if (!checkOnly && output == null) throw new IllegalArgumentException("-o <outputDir> is required unless --check-only is given");
            return new Arguments(input, output, graph, checkOnly);
        }
    }
}
