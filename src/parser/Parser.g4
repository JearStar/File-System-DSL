parser grammar Parser;
options { tokenVocab=Lexer; }

program: statement+ EOF;
statement: set | move | delete | for;
set: SET name pathname if? END;
move: MOVE exp TO exp if? END;
delete: DELETE TEXT if? END;
for: FOR name IN exp statement+ END;
if: IF condition;
condition: ENDS_IN name | STARTS_WITH name | CONTAINS name;

exp: pathname | name;
pathname: SLASH | (SLASH name)+;
name: TEXT;