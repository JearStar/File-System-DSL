package ast.evaluators;

public class EvalContext {
    public final StringBuilder errors;
    public String conditionCandidate;

    public EvalContext(StringBuilder errors) {
        this.errors = errors;
    }
}
