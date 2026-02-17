lexer grammar FileSystemLexer;

SET: 'SET' WS* -> mode(EXP_MODE);
MOVE: 'MOVE' WS* -> mode(EXP_MODE);
DELETE: 'DELETE' WS* -> mode(EXP_MODE);
COPY: 'COPY' WS* -> mode(EXP_MODE);
ZIP: 'ZIP' WS* -> mode(EXP_MODE);
UNZIP: 'UNZIP' WS* -> mode(EXP_MODE);
FOR: 'FOR' WS* -> mode(EXP_MODE);
LIST: 'LIST' WS* -> mode(EXP_MODE);
PRINT: 'PRINT' WS* -> mode(EXP_MODE);
MKDIR: 'MKDIR' WS* -> mode(EXP_MODE);
END: 'END' WS*;

SEMICOLON: ';';

// Line breaks are ignored during tokenization (note that this rule only applies in DEFAULT_MODE, not IDENT_MODE)
WS : [\r\n\t ] -> channel(HIDDEN);

// Mode specifically for tokenizing statement inner tokens
mode EXP_MODE;
VAR: 'VAR';
DIR: 'DIR';
FILE: 'FILE';
IN: 'IN';
DO: 'DO' -> mode(DEFAULT_MODE);
IF: 'IF';
ENDS_IN: 'ENDS_IN';
STARTS_WITH: 'STARTS_WITH';
CONTAINS: 'CONTAINS';
IS_FILE: 'IS_FILE';
IS_DIRECTORY: 'IS_DIRECTORY';
SIZE: 'SIZE';

LT: '<';
GT: '>';
LE: '<=';
GE: '>=';
EQ: '==';
NEQ: '!=';

AND: 'AND';
OR: 'OR';
NOT: 'NOT';

LPAREN: '(';
RPAREN: ')';

VARNAME: [A-Za-z][A-Za-z0-9\-_]*;
NUMBER: [0-9]+;
NAME: [A-Za-z0-9_./:\\-]+;

WS_EXP: [ \r\n\t]+ -> channel(HIDDEN);
SPACE: [ \t]+ -> channel(HIDDEN);
SEMICOLON_EXP: ';' -> type(SEMICOLON), mode(DEFAULT_MODE);