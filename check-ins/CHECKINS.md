## Check-In 1

Our DSL is a scripting language that supports file system management operations, aimed at users who want to create/delete/modify files in an automated manner using simple statements.

### Some rich language features our DSL will have:
- Variables (mutable states) to store names
- Iteration over directories
- Conditional filtering based on file name/metadata (such as last modified date, file size, etc.)

### Example snippets:
- Delete all files greater than 10MB in fldr
  ```
  SET fldr /home/folder_A
  FOR X IN fldr DELETE IF X.size > 10MB
  ```
- Move all files with the extension .txt from src to dst
  ```
  SET src /home/folder_A
  SET dst /home/folder_B
  FOR X IN src MOVE dst IF ENDS_IN .txt
  ```
### How our DSL is domain-specific:

Our DSL specifically provides functionalities for file system management. Keywords will be specifically for that functionality such as DELETE, MOVE, COPY, ZIP, UNZIP, CREATE. You will be able to access file metadata such as size, extension, name, path with simple fields in dot notation (e.g. file.size) which can be used in comparison logic.

### TODO:
- Fully specify the syntax of our DSL
- Design the AST that will be used to represent our DSL

## Check-In 2
Project Proposal:
[Project Proposal.pdf](https://github.students.cs.ubc.ca/CPSC410-2025W-T2/Project1Group9/blob/main/check-ins/Project%20Proposal.pdf)

Check-in Report:
[CPSC410 Checkin 2 Report Progress.pdf](https://github.students.cs.ubc.ca/user-attachments/files/1080/CPSC410.Checkin.2.Report.Progress.pdf)
