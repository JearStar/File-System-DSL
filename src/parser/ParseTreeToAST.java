package parser;

import ast.*;

import java.util.ArrayList;
import java.util.List;

public class ParseTreeToAST extends FileSystemParserBaseVisitor<Node> {
    @Override
    public Program visitProgram(FileSystemParser.ProgramContext ctx) {
        List<Statement> statements = new ArrayList<>();
        for(FileSystemParser.StatementContext s : ctx.statement()) {
            statements.add((Statement) s.accept(this));
            //statements.add(this.visitStatement(s)); // this would avoid the cast, but technically doesn't follow the Visitor pattern (e.g. suppose Statement got extra subclasses later...). The reason it's not actually too bad here is that ANTLR doesn't actually generate a complex class hierarchy for nodes..
        }
        return new Program(statements);
    }

    @Override
    public Statement visitStatement(FileSystemParser.StatementContext ctx) {
        return (Statement) visitChildren(ctx);
    }

    @Override
    public Set visitSet(FileSystemParser.SetContext ctx) {
        return new Set((Name) ctx.varname().accept(this), (Exp) ctx.exp().accept(this));
    }

    @Override
    public Move visitMove(FileSystemParser.MoveContext ctx) {
        if (ctx.if_() != null) {
            return new Move(
                    (Exp) ctx.exp().accept(this),
                    (Destination) ctx.destination().accept(this),
                    (Condition) ctx.if_().accept(this));
        } else {
            return new Move(
                    (Exp) ctx.exp().accept(this),
                    (Destination) ctx.destination().accept(this));
        }
    }
    @Override
    public Copy visitCopy(FileSystemParser.CopyContext ctx) {
        if (ctx.if_() != null) {
            return new Copy(
                    (Exp) ctx.exp().accept(this),
                    (Destination) ctx.destination().accept(this),
                    (Condition) ctx.if_().accept(this)
            );
        } else {
            return new Copy(
                    (Exp) ctx.exp().accept(this),
                    (Destination) ctx.destination().accept(this)
            );
        }
    }

    @Override
    public Zip visitZip(FileSystemParser.ZipContext ctx) {
        if (ctx.if_() != null) {
            return new Zip(
                    (Exp) ctx.exp().accept(this),
                    (Destination) ctx.destination().accept(this),
                    (Condition) ctx.if_().accept(this)
            );
        } else {
            return new Zip(
                    (Exp) ctx.exp().accept(this),
                    (Destination) ctx.destination().accept(this)
            );
        }
    }

    @Override
    public Unzip visitUnzip(FileSystemParser.UnzipContext ctx) {
        if (ctx.if_() != null) {
            return new Unzip(
                    (Exp) ctx.exp().accept(this),
                    (Destination) ctx.destination().accept(this),
                    (Condition) ctx.if_().accept(this)
            );
        } else {
            return new Unzip(
                    (Exp) ctx.exp().accept(this),
                    (Destination) ctx.destination().accept(this)
            );
        }
    }

    @Override
    public ListFiles visitList(FileSystemParser.ListContext ctx) {
        // LIST takes a directory or a variable as argument
        return new ListFiles((Destination) ctx.destination().accept(this));
    }

    @Override
    public Print visitPrint(FileSystemParser.PrintContext ctx) {
        // PRINT can take a file, directory, or variable (any Exp)

        if (ctx.if_() != null) {
            return new Print(
                    (Name) ctx.varname().accept(this),
                    (Condition) ctx.if_().accept(this));
        } else {
            return new Print((Name) ctx.varname().accept(this));
        }
    }



    @Override
    public Delete visitDelete(FileSystemParser.DeleteContext ctx) {
        if (ctx.if_() != null) {
            return new Delete(
                    (Exp) ctx.exp().accept(this),
                    (Condition) ctx.if_().accept(this));
        } else {
            return new Delete((Exp) ctx.exp().accept(this));
        }
    }
    @Override
    public Mkdir visitMkdir(FileSystemParser.MkdirContext ctx) {
        Destination dest = (Destination) ctx.destination().accept(this);

        if (ctx.if_() != null) {
            Condition cond = (Condition) ctx.if_().accept(this);
            return new Mkdir(dest, cond); // Uses the two-argument constructor
        } else {
            return new Mkdir(dest); // Uses the single-argument constructor
        }
    }

    @Override
    public For visitFor(FileSystemParser.ForContext ctx) {
        List<Statement> statements = ctx
                .statement()
                .stream()
                .map(statementCtx -> (Statement) statementCtx.accept(this))
                .toList();
        return new For(
                (Name) ctx.varname().accept(this),
                (Destination) ctx.destination().accept(this),
                statements);
    }

    @Override
    public Condition visitOrExprList(FileSystemParser.OrExprListContext ctx) {
        // Start with the first conditionTerm
        Condition result = (Condition) ctx.conditionTerm(0).accept(this);

        // Combine all remaining terms with OR
        for (int i = 1; i < ctx.conditionTerm().size(); i++) {
            Condition next = (Condition) ctx.conditionTerm(i).accept(this);
            result = new OrCondition(result, next);
        }

        return result;
    }

    @Override
    public Condition visitAndExprList(FileSystemParser.AndExprListContext ctx) {
        // Start with the first conditionFactor
        Condition result = (Condition) ctx.conditionFactor(0).accept(this);

        // Combine all remaining factors with AND
        for (int i = 1; i < ctx.conditionFactor().size(); i++) {
            Condition next = (Condition) ctx.conditionFactor(i).accept(this);
            result = new AndCondition(result, next);
        }

        return result;
    }

    @Override
    public Condition visitNotExpr(FileSystemParser.NotExprContext ctx) {
        return new NotCondition((Condition) ctx.conditionFactor().accept(this));
    }

    @Override
    public Condition visitParens(FileSystemParser.ParensContext ctx) {
        return (Condition) ctx.conditionExpr().accept(this);
    }

    @Override
    public Condition visitAtomicCond(FileSystemParser.AtomicCondContext ctx) {
        return (Condition) ctx.atomicCondition().accept(this);
    }

    @Override
    public EndsIn visitEnds(FileSystemParser.EndsContext ctx) {
        return new EndsIn((Name) ctx.name().accept(this));
    }

    @Override
    public StartsWith visitStarts(FileSystemParser.StartsContext ctx) {
        return new StartsWith((Name) ctx.name().accept(this));
    }

    @Override
    public Contains visitContains(FileSystemParser.ContainsContext ctx) {
        return new Contains((Name) ctx.name().accept(this));
    }

    @Override
    public IsFile visitIsFile(FileSystemParser.IsFileContext ctx) {
        return new IsFile();
    }

    @Override
    public IsDirectory visitIsDirectory(FileSystemParser.IsDirectoryContext ctx) {
        return new IsDirectory();
    }


    @Override
    public Size visitSize(FileSystemParser.SizeContext ctx) {
        Size.Comparator comp = switch (ctx.comparator().getText()) {
            case "<" -> Size.Comparator.LT;
            case "<=" -> Size.Comparator.LE;
            case ">" -> Size.Comparator.GT;
            case ">=" -> Size.Comparator.GE;
            case "==" -> Size.Comparator.EQ;
            case "!=" -> Size.Comparator.NEQ;
            default -> throw new IllegalArgumentException("Unknown comparator: " + ctx.comparator().getText());
        };

        int size = Integer.parseInt(ctx.NUMBER().getText());
        return new Size(comp, size);
    }


    @Override
    public Exp visitExp(FileSystemParser.ExpContext ctx) {
        return (Exp) visitChildren(ctx);
    }

    @Override
    public Filepath visitFilepath(FileSystemParser.FilepathContext ctx) {
        return new Filepath(((Name) ctx.name().accept(this)).getText());
    }

    @Override
    public Directory visitDirectory(FileSystemParser.DirectoryContext ctx) {
        return new Directory(((Name) ctx.name().accept(this)).getText());
    }

    @Override
    public Name visitName(FileSystemParser.NameContext ctx) {
        return new Name(ctx.getText());
    }

    @Override
    public Name visitVarname(FileSystemParser.VarnameContext ctx) {
        return new Name(ctx.VARNAME().getText());
    }

    @Override
    public Destination visitDestination(FileSystemParser.DestinationContext ctx) {
        return (Destination) visitChildren(ctx);
    }
}
