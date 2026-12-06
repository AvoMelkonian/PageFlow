# PageFlow

PageFlow is a DSL front end for parsing web application descriptions into a syntax tree.

## Build and test

```sh
mvn clean compile
mvn clean test
```

Run the parser on a source file:

```sh
mvn dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
java -cp "target/classes;$(Get-Content target/classpath.txt)" com.pageflow.dsl.Main examples/exam_portal.dsl
```

On PowerShell, the semicolon separates classpath entries. The equivalent direct Java command is `java -cp "target/classes;<ANTLR runtime jar>" com.pageflow.dsl.Main path/to/file.dsl`.

## Token dump

Add `--tokens` before or after the input path to print each token's symbolic type name, text, one-based line, and zero-based column before parsing:

```sh
java -cp "target/classes;$(Get-Content target/classpath.txt)" com.pageflow.dsl.Main --tokens examples/exam_portal.dsl
```

Line and column positions in syntax diagnostics use ANTLR's one-based line and zero-based column convention.

## Assumptions

- The supported type names are `int`, `string`, and `bool`.
- Function declarations use `func name(type parameter, ...): type { statements return expression; }`.
- Controller declarations use `controller name reads input [, input ...] { if (expression) go Page [with expression]; ... otherwise go Page [with expression]; }`.
- `head` contains simple `key: "string value";` entries.
- `body` contains HTML elements, attributes with optional quoted string values, text, and `{ expression }` interpolations. HTML tag and attribute names are generic identifiers within HTML mode. Element closing names are parsed but their matching names are not checked in this syntax-only phase.
- A page body is required; page variables precede the optional head, and an optional `requires role name;` clause follows the body.
- Comments are retained on ANTLR's hidden channel. Unsupported characters and unterminated strings are surfaced as parser-visible tokens.

## Syntax error examples

The invalid fixtures under `src/test/resources/invalid/` begin with `// EXPECT line:column` and assert the first diagnostic location:

- `missing_brace.dsl`: `6:0: <ANTLR message>` (missing page closing brace at end of input).
- `bad_operator.dsl`: `3:13: <ANTLR message>` (unexpected `*` after `+`).
- `unterminated_string.dsl`: `2:21: <ANTLR message>` (unterminated string token).
- `unknown_character.dsl`: `2:14: <ANTLR message>` (unsupported `@` character).

ANTLR supplies the message text; the CLI prints diagnostics in `line:column: message` form and exits with status 1 when any are present.
