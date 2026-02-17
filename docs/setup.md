## Instructions For Running Program
1. Download the JAR file from [releases](https://github.students.cs.ubc.ca/CPSC410-2025W-T2/Project1Group9/releases)
2. Write your script and save it
3. In your command line interface, execute the JAR file by passing the script path as an argument
```
java -jar FSScriptRunner.jar <script path>
```

## Versioning 
For this project to compile correctly, ensure that you use Java language level 20 and SDK version > 25 (e.g Coretto 25). 
You can change this in File > Project Structure > Project. Additionally, please use Java version >= 17 in your terminal.
You can check this running `java --version` and `javac --version` in your terminal, and change this with the following
command if required (JDK 17+ must be installed, ensure you specify the correct version in the command below if you are 
not using 17).
```
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH="$JAVA_HOME/bin:$PATH"
javac -version
```