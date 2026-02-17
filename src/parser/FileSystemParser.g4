parser grammar FileSystemParser;
options { tokenVocab=FileSystemLexer; }

program: statement+ EOF;
statement: set | move | delete | copy | zip | unzip | for | list | print | mkdir;
set: SET varname exp SEMICOLON;
move: MOVE exp destination if? SEMICOLON;
delete: DELETE exp if? SEMICOLON;
copy: COPY exp destination if? SEMICOLON;
zip: ZIP exp destination if? SEMICOLON;
unzip: UNZIP exp destination if? SEMICOLON;
for: FOR varname IN destination DO statement+ END SEMICOLON;
list: LIST destination SEMICOLON;
mkdir: MKDIR destination if? SEMICOLON;
print: PRINT varname if? SEMICOLON;

if: IF conditionExpr;

conditionExpr
    : conditionTerm (OR conditionTerm)*       # OrExprList
    ;

conditionTerm
    : conditionFactor (AND conditionFactor)*  # AndExprList
    ;

conditionFactor
    : NOT conditionFactor                 # NotExpr
    | LPAREN conditionExpr RPAREN         # Parens
    | atomicCondition                     # AtomicCond
    ;


atomicCondition: ends | starts | contains | size | isFile | isDirectory;

ends: ENDS_IN name;
starts: STARTS_WITH name;
contains: CONTAINS name;
size: SIZE comparator NUMBER;
isFile: IS_FILE;
isDirectory: IS_DIRECTORY;

comparator: LT | GT | LE | GE | EQ | NEQ;

exp: filepath | destination;
destination: directory | varname;
filepath: FILE name;
directory: DIR name;
varname: VAR VARNAME;
name: NAME | VARNAME;
