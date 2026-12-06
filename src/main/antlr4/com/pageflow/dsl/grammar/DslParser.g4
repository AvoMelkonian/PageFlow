parser grammar DslParser;

options { tokenVocab = DslLexer; }

// A complete DSL source file.
program : topLevelDecl* EOF ;

// One supported top-level declaration.
topLevelDecl : roleDecl | funcDecl | pageDecl | controllerDecl ;

// A named role declaration.
roleDecl : ROLE NAME SEMI ;

// A function with typed parameters, a return type, statements, and a final return.
funcDecl : FUNC NAME LPAREN params? RPAREN COLON type LBRACE statement* returnStmt RBRACE ;

// A comma-separated list of typed parameter declarations.
params : param (COMMA param)* ;

// One typed parameter.
param : type NAME ;

// A supported primitive type.
type : INT_TYPE | STRING_TYPE | BOOL_TYPE ;

// A page with optional local variables, head metadata, body markup, and role requirement.
pageDecl : PAGE NAME LBRACE varDecl* headBlock? bodyBlock requiresClause? RBRACE ;

// A page requirement naming a role.
requiresClause : REQUIRES ROLE NAME SEMI ;

// A local variable declaration with an optional initializer.
varDecl : VAR type NAME (ASSIGN expr)? SEMI ;

// A head section containing simple key and string-value entries.
headBlock : HEAD LBRACE headEntry* RBRACE ;

// A key-value entry in the head section.
headEntry : NAME COLON STRING SEMI? ;

// A body containing zero or more HTML nodes.
bodyBlock : BODY LBRACE htmlNode* RBRACE ;

// An HTML element, text node, or expression interpolation.
htmlNode : htmlElement | HTML_TEXT | LBRACE expr RBRACE ;

// A nested or self-closing HTML element with optional attributes.
htmlElement : HTML_OPEN HTML_NAME htmlAttribute* (HTML_SLASH HTML_GT | HTML_GT htmlNode* HTML_CLOSE_OPEN HTML_NAME HTML_GT) ;

// A string-valued HTML attribute.
htmlAttribute : HTML_NAME (ASSIGN STRING)? ;

// A controller with input names, conditional routes, and a required fallback route.
controllerDecl : CONTROLLER NAME READS NAME (COMMA NAME)* LBRACE ifClause* defaultClause RBRACE ;

// A conditional controller route.
ifClause : IF LPAREN expr RPAREN GO NAME withClause? SEMI ;

// A default controller route.
defaultClause : OTHERWISE GO NAME withClause? SEMI ;

// Optional route data expression.
withClause : WITH expr ;

// One statement allowed in function bodies and conditional blocks.
statement : varDecl | assignmentStmt | ifStmt | returnStmt | goStmt | callStmt ;

// An assignment to a named local variable.
assignmentStmt : NAME ASSIGN expr SEMI ;

// A conditional statement with an optional otherwise block.
ifStmt : IF LPAREN expr RPAREN LBRACE statement* RBRACE (OTHERWISE LBRACE statement* RBRACE)? ;

// A return statement.
returnStmt : RETURN expr SEMI ;

// A go statement with an optional route expression.
goStmt : GO NAME withClause? SEMI ;

// A function call used as a statement.
callStmt : callExpr SEMI ;

// An expression using logical OR.
expr : logicalOrExpr ;

// Lowest-precedence disjunction expression.
logicalOrExpr : logicalAndExpr (OR logicalAndExpr)* ;

// Logical conjunction expression.
logicalAndExpr : equalityExpr (AND equalityExpr)* ;

// Equality and inequality expression.
equalityExpr : comparisonExpr ((EQ | NE) comparisonExpr)* ;

// Relational comparison expression.
comparisonExpr : additiveExpr ((LT | LE | GT | GE) additiveExpr)* ;

// Addition and subtraction expression.
additiveExpr : multiplicativeExpr ((PLUS | MINUS) multiplicativeExpr)* ;

// Multiplication and division expression.
multiplicativeExpr : unaryExpr ((STAR | SLASH) unaryExpr)* ;

// Unary logical negation or numeric negation.
unaryExpr : (BANG | MINUS) unaryExpr | postfixExpr ;

// Postfix calls and member access.
postfixExpr : primaryExpr (DOT NAME | LPAREN args? RPAREN)* ;

// A literal, name, or parenthesized expression.
primaryExpr : INT | STRING | TRUE | FALSE | NAME | LPAREN expr RPAREN ;

// A named function call used in postfix expressions.
callExpr : NAME LPAREN args? RPAREN ;

// A comma-separated list of call arguments.
args : expr (COMMA expr)* ;
