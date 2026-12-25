# PageFlow

PageFlow compiles a small web-application DSL into PHP controllers and executable PHP views. The grammar supports role declarations, pages with HTML bodies, conditional controllers, and typed functions.

## Build and test

```sh
mvn clean test
mvn package
```

The packaged jar has `com.pageflow.dsl.Main` as its entry point and includes a manifest class path for the runtime dependency copied to `target/lib/`.

## CLI

```text
java -jar target/pageflow-1.0-SNAPSHOT.jar <input.dsl> -o <outputDir> [--graph] [--check-only]
```

`<input.dsl>` is required. `-o <outputDir>` is required for generation and the directory is created when needed. `--graph` writes `nav.dot`. `--check-only` runs parsing and all semantic passes without generating files, so it does not require `-o`.

Syntax and semantic diagnostics use the shared fixed-width table printer. Any error exits with status 1 and prevents output generation. A successful check prints `No semantic errors` and exits with status 0.

For the code generation demo and output layout, see [README-codegen.md](README-codegen.md).

## Language notes

- Supported primitive types are `int`, `string`, and `bool`.
- Function declarations use `func name(type parameter, ...): type { statements return expression; }`.
- Controller declarations use `controller name reads input [, input ...] { if (expression) go Page [with expression]; ... otherwise go Page [with expression]; }`.
- `head` contains simple `key: "string value";` entries.
- `body` contains HTML elements, attributes with optional quoted string values, text, and `{ expression }` interpolations.
- A page may end with `requires role name;`. Protected pages check `$_SESSION['role']` directly, redirect guests to `/signin`, and return HTTP 403 for a logged-in user with the wrong role. The `SignIn` page must not require a role.
