# PageFlow code generation demo

Build and run the Windows demo from the repository root:

```powershell
./demo.ps1
```

The script runs the Maven build, checks one valid and one invalid DSL program, and generates the exam portal into `output/exam-portal` with its navigation graph. It prints commands for serving the output with PHP and rendering the graph with Graphviz. PHP is needed to serve and lint generated PHP; Graphviz is needed only for rendering the DOT file.

The CLI accepts:

```text
java -jar target/pageflow-1.0-SNAPSHOT.jar <input.dsl> -o <outputDir> [--graph] [--check-only]
```

`--check-only` requires no output directory and runs parsing plus every semantic pass. Any syntax or semantic error is printed through the shared diagnostic table and exits with status 1. Successful generation writes:

```text
<outputDir>/
  runtime.php
  controllers/<Controller>.php
  views/<Page>.php
  <lowercase-page>/index.php
  nav.dot                         (only with --graph)
```

Views are executable PHP so each protected page can enforce its own role check and escape interpolated values. Lowercase page route directories make links such as `/courses` work with `php -S localhost:8000 -t <outputDir>`. The runtime expects the host application to set `$_SESSION['role']`: visitors without a role are redirected to `/signin`, and logged-in users with a different role receive HTTP 403. The `SignIn` page must remain role-free.

`NavigationPass` resolves a root-relative `/<lowercase-page-name>` link to a page when that page exists. Unmatched links become external DOT nodes and produce a warning. Controller route edges use `ctrl_<name>` and `page_<name>` nodes.
