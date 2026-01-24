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


### Modular design for the software system: what is the input, output of each component? Who is responsible for each component? Do you want to be jointly responsible for some components?
Everyone will work on components individually. We will work together to integrate components. We think this will make it easier to work in parallel. If a team member struggles with creating a particular module then we will pair program and work together to debug/code.

### What is the data at each interface point? Are there invariants over the data other than the class structure?
- The parser takes an ASCII string
- The parser passes outputs an AST (which we will later define) for the evaluator to process
- Finally, the evaluator interacts with the file system, writing data to memory as needed.

### How will you be able to build component X independently? Can you write tests for component X independently of its dependent components?
- **AST** &mdash; the main bottleneck, which will prevent us from fully implementing the parser and evaluator.
- **Parser** &mdash; the tokenization of the DSL string can be written without the AST.
- **Evaluator** &mdash; the general structure and the way Java interfaces with the file system can be worked on before the AST is done.
- **Unit Tests** &mdash; can be written on the go as the project materializes.

We can build component X independently by using “dummy” modules for now . This might look like building out the “structure” of the project at first with our entire team, so we have an idea of how the components fit together, and then working on components individually using the dummy modules as “fill-ins” for the modules that are not finished. This will allow us to work on building components independently without having to worry too much about dependencies being finished.

### Who will be responsible for writing which tests, and when (will the same people write the tests as the code)?
We will each write unit tests for our own modules. When all the modules are done, we can collaboratively work on the integration and end-to-end tests.

### Are there design or other project tasks (possibly including team management), other than these components, that need to be assigned/completed?
No, we will make design decisions together.


### Roadmap/timeline(s) for what should be done when, and how you will synchronise/check-in with each other to make sure progress is on-track. Talk clearly with your team members about your expectations for communication and progress, and what you will do as a team if someone falls behind.
Summary of progress so far:
Project proposal done. General DSL features outlined. Brainstormed DSL syntax.

**Roadmap/Timeline**

Week 1 - Language Design & Setup
- Finalize DSL scope, syntax, and command-line usage
- Define grammar and example scripts
- Set up repository and project structure
- Decide how DSL programs are passed in (file or stdin)
- Write interfaces and points of data exchange

Week 2 - Parsing Pipeline
- Implement tokenizer and parser
- Build parse tree -> AST conversion
- Add syntax and static error checking
- Test using command-line inputs

Week 3 - Semantics & Execution
- Implement variables, iteration, and conditionals
- Add static and dynamic checks
- Implement file system execution logic
- Test scripts via the command line

Week 4 - Polish & Documentation
- Improve CLI error messages and output
- Handle edge cases and unsafe operations
- Write documentation and CLI usage examples
- Prepare demo and final report
