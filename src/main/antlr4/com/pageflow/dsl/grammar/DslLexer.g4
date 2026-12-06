lexer grammar DslLexer;

tokens { UNTERMINATED_COMMENT }

@members {
    private boolean htmlBodyOpening = true;
    private boolean htmlTag = false;
}

// A role declaration keyword.
ROLE : 'role' ;
// A function declaration keyword.
FUNC : 'func' ;
// A page declaration keyword.
PAGE : 'page' ;
// A controller declaration keyword.
CONTROLLER : 'controller' ;
// A variable declaration keyword.
VAR : 'var' ;
// A head block keyword.
HEAD : 'head' ;
// A body keyword that switches lexing to HTML mode until its opening brace is read.
BODY : 'body' {htmlBodyOpening = true;} -> pushMode(HTML_MODE) ;
// A required role clause keyword.
REQUIRES : 'requires' ;
// A controller input declaration keyword.
READS : 'reads' ;
// A conditional keyword.
IF : 'if' ;
// A controller route or conditional fallback keyword.
GO : 'go' ;
// A controller route data keyword.
WITH : 'with' ;
// A conditional fallback keyword.
OTHERWISE : 'otherwise' ;
// A return statement keyword.
RETURN : 'return' ;
// A type name.
INT_TYPE : 'int' ;
// A type name.
STRING_TYPE : 'string' ;
// A type name.
BOOL_TYPE : 'bool' ;
// Boolean literal true.
TRUE : 'true' ;
// Boolean literal false.
FALSE : 'false' ;

// Equality operator.
EQ : '==' ;
// Inequality operator.
NE : '!=' ;
// Less-than-or-equal operator.
LE : '<=' ;
// Greater-than-or-equal operator.
GE : '>=' ;
// Logical conjunction operator.
AND : '&&' ;
// Logical disjunction operator.
OR : '||' ;
// Arrow punctuation.
ARROW : '->' ;
// Addition operator.
PLUS : '+' ;
// Subtraction operator.
MINUS : '-' ;
// Multiplication operator.
STAR : '*' ;
// Division operator.
SLASH : '/' ;
// Assignment operator.
ASSIGN : '=' ;
// Less-than operator.
LT : '<' ;
// Greater-than operator.
GT : '>' ;
// Logical negation operator.
BANG : '!' ;
// Left parenthesis punctuation.
LPAREN : '(' ;
// Right parenthesis punctuation.
RPAREN : ')' ;
// Left square bracket punctuation.
LBRACK : '[' ;
// Right square bracket punctuation.
RBRACK : ']' ;
// Left brace punctuation.
LBRACE : '{' ;
// Right brace punctuation.
RBRACE : '}' {if (!_modeStack.isEmpty()) popMode();} ;
// Comma punctuation.
COMMA : ',' ;
// Semicolon punctuation.
SEMI : ';' ;
// Colon punctuation.
COLON : ':' ;
// Dot punctuation.
DOT : '.' ;

// Decimal integer literal.
INT : [0-9]+ ;
// Double-quoted string with escaped quote and backslash handling.
STRING : '"' ( '\\' ["\\] | ~["\\\r\n] )* '"' ;
// An unterminated string becomes a parser-visible error token.
UNTERMINATED_STRING : '"' ( '\\' ["\\] | ~["\\\r\n] )* ( '\r'? '\n' | EOF ) ;
// Identifier; keyword rules above take priority on equal-length matches.
NAME : [a-zA-Z_] [a-zA-Z_0-9]* ;

// A line comment is hidden from the parser.
LINE_COMMENT : '//' ~[\r\n]* -> channel(HIDDEN) ;
// A block comment accumulates in comment mode and is emitted on the hidden channel when closed.
BLOCK_COMMENT_START : '/*' -> more, pushMode(COMMENT_MODE) ;
// Default-mode whitespace is skipped.
WS : [ \t\r\n]+ -> skip ;
// Any unsupported default-mode character is visible to the parser.
ERROR_CHAR : . ;

// The HTML mode is entered by BODY and starts with the page body's opening brace.
mode HTML_MODE;

// The page body opening brace is returned to the parser as LBRACE.
HTML_BODY_OPEN : '{' {htmlBodyOpening}? {htmlBodyOpening = false;} -> type(LBRACE) ;
// An embedded expression starts a temporary default-mode expression and returns to HTML mode at its closing brace.
HTML_EXPR_OPEN : '{' {!htmlBodyOpening}? -> type(LBRACE), pushMode(DEFAULT_MODE) ;
// The body closing brace returns to the default DSL mode.
HTML_BODY_CLOSE : '}' -> type(RBRACE), popMode ;
// A closing HTML tag opener.
HTML_CLOSE_OPEN : '</' {htmlTag = true;} ;
// An opening HTML tag opener.
HTML_OPEN : '<' {htmlTag = true;} ;
// HTML tag punctuation.
HTML_EQUALS : '=' -> type(ASSIGN) ;
// HTML tag string attribute value.
HTML_STRING : '"' ( '\\' ["\\] | ~["\\\r\n] )* '"' -> type(STRING) ;
// An unterminated HTML string remains visible to the parser as an error token.
HTML_UNTERMINATED_STRING : '"' ( '\\' ["\\] | ~["\\\r\n] )* ( '\r'? '\n' | EOF ) -> type(UNTERMINATED_STRING) ;
// Common HTML element and attribute names are lexed only in HTML mode.
HTML_NAME : {htmlTag}? [a-zA-Z_] [a-zA-Z_0-9-]* ;
// HTML tag terminator.
HTML_GT : '>' {htmlTag = false;} ;
// HTML self-closing tag marker.
HTML_SLASH : '/' ;
// Optional spacing before the body opening brace is not body content.
HTML_BODY_WS : [ \t\r\n]+ {htmlBodyOpening}? -> skip ;
// Spacing between HTML tag attributes is ignored by the syntax parser.
HTML_TAG_WS : [ \t\r\n]+ {htmlTag}? -> skip ;
// Whitespace inside HTML is retained as text.
HTML_WS : {!htmlTag}? [ \t\r\n]+ -> type(HTML_TEXT) ;
// HTML text content.
HTML_TEXT : {!htmlTag}? ~[<{} \t\r\n]+ ;
// Unrecognized HTML punctuation is surfaced for parser reporting.
HTML_ERROR_CHAR : . -> type(ERROR_CHAR) ;

// Block comment mode preserves all characters until its terminator.
mode COMMENT_MODE;

// A block comment terminator emits the accumulated hidden token.
COMMENT_END : '*/' -> channel(HIDDEN), popMode ;
// Any character before the terminator is accumulated into the comment token.
COMMENT_CHAR : . -> more ;
// An unterminated block comment becomes a visible parser error token.
COMMENT_EOF : EOF -> type(UNTERMINATED_COMMENT), popMode ;
