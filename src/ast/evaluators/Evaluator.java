package ast.evaluators;

import ast.*;
import ast.Number;

import java.util.HashMap;
import java.util.Map;

public class Evaluator implements TinyVarsVisitor<StringBuilder,Integer> {
    // Map to store our current variable assignments
    // (note that we can only use names as keys here because we have implemented hashCode for them based on comparing the strings they contain!)
    private final Map<Name, Integer> symbolTable = new HashMap<>();

    @Override
    public Integer visit(StringBuilder errors, Program p) {
        for (Statement s : p.getStatements()) {
            s.accept(errors,this);
            if(!errors.isEmpty()) {
                break; // terminate evaluation if we have an error already
            }
        }
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, Name name) {
        if(!symbolTable.containsKey(name)) { // check for declaration
            errors.append("Attempt to use variable ").append(name).append(" that wasn't declared.\n");
        } else {
            if(symbolTable.get(name) == null) {
                errors.append("Attempt to use (read) variable ").append(name).append(" that wasn't assigned a value.\n");
            } else {
                return symbolTable.get(name);
            }
        }
        return null; // dummy value; only returned in case we generated an error
    }

    public Map<Name, Integer> getSymbolTable() {
        return symbolTable;
    }
}
