## Check-In 1

Our DSL is a scripting language that supports file system management operations, aimed at users who want to create/delete/modify files in an automated manner using simple statements.

### Some rich language features our DSL will have:
- Variables (mutable states) to store names
- Iteration over directories
- Conditional filtering based on file name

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

Our DSL specifically provides functionalities for file system management. Keywords will be specifically for that functionality such as DELETE, MOVE, COPY, ZIP, UNZIP, CREATE.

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

## Check-In 3
### Explain a mockup of your concrete language design (as used for your first user study), including descriptions of both the syntax and what is meant to happen. Include the example snippets you used in your user study, and their outputs.
1. Write a statement to move the file with the name "moveme" to dst "movehere" 
Output:
```
SET movehere /destination/path;
SET moveme /source/file.ext;
MOVE moveme movehere;
```

3. Write a statement to move the file with the name "moveme" to dst "movehere" if the file starts with "move"
Output:
```
SET movehere /destination/path;
SET moveme /source/moveme.ext;
MOVE moveme IF STARTS_WITH move;
```

5. Write a loop to go through all the files in Directory/Home and move them to Directory/Desktop 
Output:
```
SET src Directory/Home
SET dst Directory/Desktop
FOR x IN src MOVE x dst
```
### Notes about your first user study. What did they find easy/difficult?

Users found using if statements quite difficult. It was not intuitive as written in our syntax, but we are unsure if it's because the actual language is difficult to understand or if there was a gap in understanding for how Antlr syntax worked. 

### What did you learn from your user(s)?

Users with no prior coding experience found the concept of using for and conditionals challenging. Users with little/none prior coding experience also tended not to utilize using the SET operation, when possible.

### Is there anything you would have done differently? Can this be done for your final user study?

I would target those more familiar with scripting languages for our user study as our DSL is designed specifically for those who would want to interact with computer systems via automation.


### What changes to your language design have you made so far, or are considering? How does this affect the example snippets you include here?
We chose to add more conditions that would make sense in the context of our language. Initially we only had ENDS_IN, but now we have other primitives such as CONTAINS and  STARTS_WITH to expand the functionality of our DSL (since file systems also have these “conditions” to search for files, we thought including them in the DSL would be nice). This doesn’t affect the provided snippets, but it does allow us to do a lot more with our DSL :) 

### Any changes to your project timeline/plan that you need to make?
Things are going to plan as of now so there are no changes that we need to make. 

### Are there new tests you can write now, based on your current project status? How can your snippets be made into unit tests, and for which component(s)?

We could write basic unit tests for each of our features, especially for the new conditions we added such as STARTS_WITH and CONTAINS. These tests would focus first on the parser by using our DSL snippets as input and checking that they parse successfully and produce the expected parse tree structure (maybe we can check this by converting the file system change into a text representation and comparing it against an “expected” text representation, TBD) 

Some options for what we could do for unit tests include: 
Verify that FOR statements correctly include an IF clause and that each condition token is recognized properly. 
Write lexer tests to ensure comments are skipped, paths are tokenized correctly, and invalid characters do not break parsing. 
Beyond grammar-level tests, we can also create unit tests for the interpreter or visitor component that translates the parse tree into executable commands, such as confirming that SET correctly stores variables, MOVE resolves destinations properly, and FOR loops apply filters as expected. 


### What about planned error handling in your components? Tests for these?
For anything syntax related, ANTLR’s generated lexer and parser will catch and report most errors. For the variable names of our mutable states, we have delegated most error handling (such as unbound ID errors) to the Evaluator to be done at runtime. Tests will be written alongside each of these components as they are implemented.

## Check-In 4
### Status of implementation. 

**Component-wise progress**
- Defined lexer grammar rules using ANTLR 
- Defined parser grammar rules using ANTLR
- AST definition done
- Plans for ZIP and UNZIP scrapped to reduce project complexity

**Which tests are passing, and which not?**

Our tests are not passing. We are still working on our test suite though and aim to finish this soon. 

**Which extra tests still need to be written/made?**

We will run tests to ensure that our implementation covers edge cases. This includes (but is not limited to):
- Nested loops
- Using  variables in loops
- Multiple conditions
- Conditions within loops
- Testing variable scope

 
### Plans for final user study.

**Are there any major differences from the previous one? If so, what are the reasons?**

We hope to explain ANTLR in more detail to participants to avoid confusion about ANTLR itself. This is because our participants were quite confused with how ANTLR worked and that confounded our user study (as people were more focused on ANTLR than our actual language. This will also ideally resolve confusion about how to use variables and for loops, which was another issue we faced in the first user study. 
Finally, we’re aiming to write some light documentation to serve as an introduction to our language. This will go hand in hand with the ANTLR explanation to ensure that people are given the correct tools to actually use the language.

**Make sure to find suitable users (different from the first study!)**

We aim to focus more on people with programming knowledge, as we aim to target the tool towards administrators with background programming knowledge. Previously the demographic was just anyone, and users with no programming knowledge sometimes struggled to use the language even though they understood the tasks.


### Planned timeline for the remaining days.

**Plans for integration/end-to-end testing. Be sure to test for smooth error-handling (as well as expected results working). Make sure to schedule some time for bug-fixing!**

We’re aiming to have our AST done by the end of this week, as it will help facilitate writing the code for all of the remaining modules. By the end of next week, we aim to have all the main functionality of the app completed.  Once the DSL is complete we intend to run end to end testing and bug fixing if necessary, and start writing documentation in preparation for our final user study. We’re aiming to create some sample files as well to complement our documentation. 

Modules? (+ What parts of the project do we need to code) 
Error checking
Parse Tree to AST? 
AST 
UI? 

## Check-In 5
### Status of user study (should be completed this week at the latest)

We have not conducted our second user study pending last-minute code changes. We are hoping to see improvement in the understanding of our language and have participants be able to complete the tasks more easily now that we’ve reworked some part of our DSL.

### Are there any last changes to your design, implementation or tests? What will these improvements enable?

We had some minor ANTLR syntax changes to make things a bit easier for us to implement; for example, we removed the optional if statement for SET because we thought it didn’t make sense to conditionally set a variable in our language (i.e if we want to explicitly declare a variable we wouldn’t have an if condition for this because we know we want to declare it). We also added expression type keywords to help the parser be locally-deterministic.

### Plans for final video (possible draft version).

Matthew will create the final video. The plan is to show off each of the features and then have a couple of sample scripts run that can do cool things in our languages, like moving bulk files around and deleting files based on their suffixes.

### Planned timeline for the remaining days.

In the remaining days, we will put some finishing touches on the evaluator and keep testing for bugs, then conduct our final user study. We aim to also work on some documentation once the project is fully complete and clean up the code/refactor as needed. 
