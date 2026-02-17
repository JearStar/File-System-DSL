parser grammar FileSystemParser;
options { tokenVocab=FileSystemLexer; }

program: statement+ EOF;
statement: set | move | delete | for;
set: SET varname exp SEMICOLON;
move: MOVE exp destination if? SEMICOLON;
delete: DELETE exp if? SEMICOLON;
for: FOR varname IN destination DO statement+ END;

if: IF condition;
condition: ends | starts | contains | size | isFile | isDirectory;
ends: ENDS_IN name;
starts: STARTS_WITH name;
contains: CONTAINS name;
size: SIZE comparator NUMBER;
isFile: IS_FILE;
isDirectory: IS_DIRECTORY;
comparator: LT | GT | LE | GE | EQ | NEQ;
// filepath must end in a file. directory must be a folder.
exp: filepath | destination;
destination: directory | varname;
filepath: FILE name;
directory: DIR name;
varname: VAR VARNAME;
name: NAME;