parser grammar Parser;
options { tokenVocab=Lexer; }

program: statement+ EOF;
statement: set | move | delete | for;
set: SET name pathname if? END;
move: MOVE exp TO exp if? END;
delete: DELETE TEXT if? END;
for: FOR name IN exp statement+ END;
if: IF condition;

condition: ends | starts | contains;
ends: ENDS_IN name;
starts: STARTS_WITH name;
contains: CONTAINS name;

exp: pathname | name;
pathname: SLASH | (SLASH name)+;
name: TEXT;