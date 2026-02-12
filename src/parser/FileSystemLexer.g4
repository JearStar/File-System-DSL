lexer grammar FileSystemLexer;

SET: 'SET' WS* -> mode(EXP_MODE);
MOVE: 'MOVE' WS* -> mode(EXP_MODE);
DELETE: 'DELETE' WS* -> mode(EXP_MODE);
FOR: 'FOR' WS* -> mode(EXP_MODE);
END: 'END' WS* -> mode(EXP_MODE);

// Line breaks are ignored during tokenization (note that this rule only applies in DEFAULT_MODE, not IDENT_MODE)
WS : [\r\n\t ] -> channel(HIDDEN);

// Mode specifically for tokenizing statement inner tokens
mode EXP_MODE;
VAR: 'VAR';
DIR: 'DIR';
FILE: 'FILE';
IN: 'IN';
IF: 'IF';
ENDS_IN: 'ENDS_IN';
STARTS_WITH: 'STARTS_WITH';
CONTAINS: 'CONTAINS';
VARNAME: [A-Za-z][A-Za-z0-9\-_]*;
PATH: [A-Za-z0-9\-_/.]+;
NAME: [A-Za-z0-9\-_.]+;
SPACE: [ \t]+ -> channel(HIDDEN);
SEMICOLON: ';' -> mode(DEFAULT_MODE);