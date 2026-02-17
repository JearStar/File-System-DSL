# File System DSL — Language Syntax

This DSL provides a simple scripting language for performing file management operations such as moving, deleting, and iterating over files and directories.

Scripts consist of a sequence of statements executed from top to bottom.

---

## Program Structure

A program is one or more statements:

```dsl
statement;
statement;
statement;
```

## Expressions Overview
Expressions represent either files, directories, or variables, where variables can contain either filepaths or directories. 
Note that paths should generally refer to absolute paths (i.e start from root directory).
```agsl
FILE <path>
DIR <path>
VAR <variable>
```

- Variables are special in that they store references to files or directories. They must be set using the `SET` keyword, and declared using `VAR`. 


Examples 
```agsl
FILE /Users/user/a.txt
DIR /Users/user/docs
VAR myFile
```

When documentation refers to "expressions", it means that any of these 3 items can be used in the statement. 

## Conditionals Overview 
Conditions allow filtering files during MOVE and DELETE. 

`ENDS_IN`
- Evaluates to true if filename ends with text. False otherwise.

Example
```agsl
DELETE VAR file IF ENDS_IN .pdf;
```


`STARTS_WITH`
- Evalutes to true if filename starts with text. False otherwise.

Example 
```agsl
MOVE VAR file IF STARTS_WITH temp;
```

`CONTAINS`
- Evalutes to true if filename contains text. False otherwise. 

Example 
```agsl
MOVE VAR file VAR archive IF CONTAINS report;
```
## Statements Overview

`SET` 
- Assign a file or directory to a variable

```agsl
SET VAR <name> <expression>;
```

Example
```agsl
SET VAR source FILE /Users/alex/test.pdf;
SET VAR dest DIR /Users/alex/archive;
```

`MOVE`
- Move a file into a destination directory
- Can optionally chain with condition to create a conditional move  
```agsl
MOVE <expression> <destination>;
```
Example 
```agsl
MOVE VAR source VAR dest IF ENDS_IN .pdf;
```

`DELETE`
- Delete a file


`FOR`
- Iterate over files/directories inside a directory
```agsl
FOR VAR <item> IN <destination> DO
    statement+
END
```
Example 
```agsl
FOR VAR file IN DIR /Users/alex/downloads DO
    DELETE VAR file IF ENDS_IN .tmp;
END
```

## Example Scripts 
The following are valid example scripts that can be used in our DSL. 

- Move report.pdf to your archive folder

```agsl
SET VAR source FILE /Users/user/report.pdf;
SET VAR archive DIR /Users/user/archive;

MOVE VAR source VAR archive;
```

- Delete all files that end in .tmp 
```agsl
FOR VAR file IN DIR /Users/alex/downloads DO
    DELETE VAR file IF ENDS_IN .tmp;
END
```

## Additional Notes 
- Statements execute sequentially.
- Conditions only apply when explicitly specified.
- Filenames are matched using simple text comparisons.