lexer grammar FileSystemLexer;

SET: 'SET' WS* -> mode(TEXT_MODE);
MOVE: 'MOVE' WS* -> mode(TEXT_MODE);
TO: 'TO' WS* -> mode(TEXT_MODE);
DELETE: 'DELETE' WS* -> mode(TEXT_MODE);
IN: 'IN' WS* -> mode(TEXT_MODE);
IF: 'IF';
FOR: 'FOR' WS* -> mode(TEXT_MODE);
SLASH: '/' -> mode(TEXT_MODE);
END: ';';

ENDS_IN: 'ENDS_IN' WS* -> mode(TEXT_MODE);
STARTS_WITH: 'STARTS_WITH' WS* -> mode(TEXT_MODE);
CONTAINS: 'CONTAINS' WS* -> mode(TEXT_MODE);

// Line breaks are ignored during tokenization (note that this rule only applies in DEFAULT_MODE, not IDENT_MODE)
WS : [\r\n\t ] -> channel(HIDDEN);

// Mode specifically for tokenizing variable names and path names
mode TEXT_MODE;
TEXT: ~[/[|\]\r\n]+ -> mode(DEFAULT_MODE);