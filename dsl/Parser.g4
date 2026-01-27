parser grammar Parser;
options { tokenVocab=Lexer; }

program: statement+ EOF;
statement: set | move | for;
set: SET TEXT TEXT if? END;
move: MOVE TEXT TEXT if? END;
delete: DELETE TEXT if? END;
for: FOR TEXT in statement+ END;
in: IN TEXT;
if: IF condition;
condition: ENDS_IN TEXT | STARTS_WITH TEXT | CONTAINS TEXT;
