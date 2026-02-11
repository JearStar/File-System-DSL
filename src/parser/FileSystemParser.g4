parser grammar FileSystemParser;
options { tokenVocab=FileSystemLexer; }

program: statement+ EOF;
statement: set | move | delete | for;
set: SET name exp SEMICOLON;
move: MOVE exp destination if? SEMICOLON;
delete: DELETE exp if? SEMICOLON;
for: FOR name IN directory statement+ END;

if: IF condition;
condition: ends | starts | contains;
ends: ENDS_IN name;
starts: STARTS_WITH name;
contains: CONTAINS name;

// filepath must end in a file. directory must be a folder.
exp: directory | name | filepath;
filepath: (SLASH name)+;
directory: SLASH | (filepath SLASH);
destination: directory | name;
name: NAME;