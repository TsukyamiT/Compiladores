package TypeCheck;

import Tuga.TugaBaseListener;
import Tuga.TugaParser;
import VM.OpCode;
import org.antlr.v4.runtime.tree.ParseTreeProperty;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;

public class TypeChecker extends TugaBaseListener {
    public final ParseTreeProperty<Types> types = new ParseTreeProperty<>();
    private final HashMap<String, Types> symbolTable = new HashMap<>();
    private boolean hasTypeCheckingErrors = false;
    private ArrayList<String> checkErrors = new ArrayList<>();

    public boolean hasTypeCheckingErrors() {
        return this.hasTypeCheckingErrors;
    }

    public ArrayList<String> getCheckErrors() {
        return checkErrors;
    }

    /*@Override
    public void exitStat(TugaParser.StatContext ctx){
        Types t = types.get(ctx.expr());
        types.put(ctx, t);
    }*/

    @Override
    public void exitEscreve(TugaParser.EscreveContext ctx) {
        Types t = types.get(ctx.expr());
        types.put(ctx, t);
    }

    @Override
    public void exitAfectacao(TugaParser.AfectacaoContext ctx) {
        Types varType = symbolTable.get(ctx.VARIABLE().getText());
        Types exprType = types.get(ctx.expr());


        if (varType == null || exprType == null || !Types.isAssignable(varType, exprType)) {
           /* System.out.printf("erro na linha %d: operador '<-' eh invalido entre %s e %s\n",
                    ctx.getStart().getLine(), varType, exprType);*/
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": operador '<-' eh invalido entre " + varType + " e " + exprType + "\n");
            types.put(ctx, Types.ERRO);
            hasTypeCheckingErrors = true;
        } else {
            types.put(ctx, varType);
        }
    }

    @Override
    public void exitBloco(TugaParser.BlocoContext ctx) {

    }

    @Override
    public void exitDeclaracao(TugaParser.DeclaracaoContext ctx) {
        Types type = Types.getTypeFromString(ctx.tipo().getText());

        for (var var : ctx.varlist().VARIABLE()) {
            String varName = var.getText();

            if (symbolTable.containsKey(varName)) {
                /*System.out.printf("erro na linha %d: variavel '%s' ja foi declarada\n",
                        var.getSymbol().getLine(), varName);*/
                checkErrors.add("erro na linha " + var.getSymbol().getLine() +
                        ": variavel '" + varName + "' ja foi declarada\n");
                hasTypeCheckingErrors = true;
            } else {
                symbolTable.put(varName, type);
                types.put(var, type);
            }
        }
    }

    @Override
    public void exitEnquanto(TugaParser.EnquantoContext ctx) {
        Types type = types.get(ctx.expr());
        if (type != Types.BOLEANO) {
            /*System.out.printf("erro na linha %d: expressao de 'enquanto' nao eh do tipo booleano\n",
                    ctx.getStart().getLine());*/
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": expressao de 'enquanto' nao eh do tipo booleano\n");
            hasTypeCheckingErrors = true;
            types.put(ctx, Types.ERRO);
        }
    }

    @Override
    public void exitSeSenao(TugaParser.SeSenaoContext ctx) {
        Types type = types.get(ctx.expr());
        if (type != Types.BOLEANO) {
            /*System.out.printf("erro na linha %d: expressao de 'se' nao eh do tipo booleano\n",
                    ctx.getStart().getLine());*/
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": expressao de 'se' nao eh do tipo booleano\n");
            hasTypeCheckingErrors = true;
            types.put(ctx, Types.ERRO);
        }
    }

    @Override
    public void exitVazia(TugaParser.VaziaContext ctx) {

    }

    @Override
    public void exitVariable(TugaParser.VariableContext ctx) {
        String varName = ctx.VARIABLE().getText();
        Types type = symbolTable.get(varName);

        if (type == null) {
            /*System.out.printf("erro na linha %d: variavel '%s' nao foi declarada\n",
                    ctx.getStart().getLine(), varName);*/
            checkErrors.add("erro na linha " + ctx.getStart().getLine() + ": variavel '" +
                    varName + "' nao foi declarada\n");
            types.put(ctx, Types.ERRO);
            this.hasTypeCheckingErrors = true;
        } else {
            types.put(ctx, type);
        }
    }

    @Override
    public void exitInt(TugaParser.IntContext ctx) {
        types.put(ctx, Types.INTEIRO);
    }

    @Override
    public void exitString(TugaParser.StringContext ctx) {
        types.put(ctx, Types.PALAVRAS);
    }

    @Override
    public void exitDouble(TugaParser.DoubleContext ctx) {
        types.put(ctx, Types.REAL);
    }

    @Override
    public void exitTrueFalse(TugaParser.TrueFalseContext ctx) {
        types.put(ctx, Types.BOLEANO);
    }

    @Override
    public void exitUminus(TugaParser.UminusContext ctx) {
        Types t = types.get(ctx.expr());
        if("-".equals(ctx.op.getText())) {
            if (t == Types.INTEIRO)
                types.put(ctx, t);
            else if(t == Types.REAL)
                types.put(ctx, t);
            else {
                types.put(ctx, Types.ERRO);
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": operador '-' eh invalido para o tipo " + t +  "\n");
                this.hasTypeCheckingErrors = true;
            }
        }
        else if(t == Types.BOLEANO && "nao".equals(ctx.op.getText()))
            types.put(ctx, t);
        else {
            types.put(ctx, Types.ERRO);
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": operador 'nao' eh invalido para o tipo " + t +  "\n");
            this.hasTypeCheckingErrors = true;
        }
    }

    @Override
    public void exitParens(TugaParser.ParensContext ctx) {
        Types t = types.get(ctx.expr());

        types.put(ctx, t);
    }

    @Override
    public void exitAddSub(TugaParser.AddSubContext ctx) {
        Types t1 = types.get(ctx.expr(0));
        Types t2 = types.get(ctx.expr(1));

        if(t1 == Types.INTEIRO && t2 == Types.REAL)
            types.put(ctx, Types.REAL);
        else if (t1 == Types.REAL && t2 == Types.PALAVRAS)
            types.put(ctx, Types.PALAVRAS);
        else if (t1 == Types.INTEIRO && t2 == Types.PALAVRAS)
            types.put(ctx, Types.PALAVRAS);
        else if (t1 == Types.BOLEANO && t2 == Types.PALAVRAS)
            types.put(ctx, Types.PALAVRAS);

        if(t2 == Types.INTEIRO && t1 == Types.REAL)
            types.put(ctx, Types.REAL);
        else if (t2 == Types.REAL && t1 == Types.PALAVRAS)
            types.put(ctx, Types.PALAVRAS);
        else if (t2 == Types.INTEIRO && t1 == Types.PALAVRAS)
            types.put(ctx, Types.PALAVRAS);
        else if (t2 == Types.BOLEANO && t1 == Types.PALAVRAS)
            types.put(ctx, Types.PALAVRAS);


        if ("+".equals(ctx.op.getText())) {
            if (t1 == Types.PALAVRAS || t2 == Types.PALAVRAS) {
                types.put(ctx, Types.PALAVRAS);
            } else if (t1 == Types.REAL || t2 == Types.REAL) {
                types.put(ctx, Types.REAL);
            } else if (t1 == Types.INTEIRO && t2 == Types.INTEIRO) {
                types.put(ctx, Types.INTEIRO);
            } else {
                types.put(ctx, Types.ERRO);
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": operador '+' eh invalido entre " + t1 + " e " + t2 + "\n");
                this.hasTypeCheckingErrors = true;
            }
        } else { // "-"
            if ((t1 == Types.REAL || t1 == Types.INTEIRO) &&
                    (t2 == Types.REAL || t2 == Types.INTEIRO)) {
                if (t1 == Types.REAL || t2 == Types.REAL)
                    types.put(ctx, Types.REAL);
                else
                    types.put(ctx, Types.INTEIRO);
            } else {
                types.put(ctx, Types.ERRO);
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": operador '-' eh invalido entre " + t1 + " e " + t2 + "\n");
                this.hasTypeCheckingErrors = true;
            }
        }
    }

    @Override
    public void exitMulDiv(TugaParser.MulDivContext ctx) {
        Types t1 = types.get(ctx.expr(0));
        Types t2 = types.get(ctx.expr(1));

        if(t1 == Types.PALAVRAS || t1 == Types.BOLEANO || t1 == Types.ERRO ||
                t2 == Types.PALAVRAS || t2 == Types.BOLEANO || t2 == Types.ERRO) {
            types.put(ctx, Types.ERRO);
            this.hasTypeCheckingErrors = true;
        }

        if(t1 == Types.INTEIRO && t2 == Types.REAL)
            types.put(ctx, Types.REAL);
        else if(t2 == Types.INTEIRO && t1 == Types.REAL)
            types.put(ctx, Types.REAL);

        if("*".equals(ctx.op.getText())){
            if(t1 == Types.REAL || t2 == Types.REAL)
                types.put(ctx, Types.REAL);
            else if(t1 == Types.INTEIRO && t2 == Types.INTEIRO)
                types.put(ctx, Types.INTEIRO);
            else {
                types.put(ctx, Types.ERRO);
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": operador '*' eh invalido entre " + t1 + " e " + t2 + "\n");
                this.hasTypeCheckingErrors = true;
            }
        }
        else if("/".equals(ctx.op.getText())){
            if(t1 == Types.REAL || t2 == Types.REAL)
                types.put(ctx, Types.REAL);
            else if(t1 == Types.INTEIRO && t2 == Types.INTEIRO)
                types.put(ctx, Types.INTEIRO);
            else {
                types.put(ctx, Types.ERRO);
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": operador '/' eh invalido entre " + t1 + " e " + t2 + "\n");
                this.hasTypeCheckingErrors = true;
            }
        }
        else if("%".equals(ctx.op.getText())){
            if(t1 == Types.INTEIRO && t2 == Types.INTEIRO)
                types.put(ctx, Types.INTEIRO);
            else {
                types.put(ctx, Types.ERRO);
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": operador '%' eh invalido entre " + t1 + " e " + t2 + "\n");
                this.hasTypeCheckingErrors = true;
            }
        }
    }

    @Override
    public void exitRelacional(TugaParser.RelacionalContext ctx) {
        Types t1 = types.get(ctx.expr(0));
        Types t2 = types.get(ctx.expr(1));

        String relOp = ctx.op.getText();

        if (t1.isNumber() && t2.isNumber())
            types.put(ctx, Types.BOLEANO);
        else {
            types.put(ctx, Types.ERRO);
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": operador '" + relOp + "' eh invalido entre " + t1 + " e " + t2 + "\n");
            this.hasTypeCheckingErrors = true;
        }
    }

    @Override
    public void exitAnd(TugaParser.AndContext ctx) {
        Types t1 = types.get(ctx.expr(0));
        Types t2 = types.get(ctx.expr(1));
        if (t1 == Types.BOLEANO && t2 == Types.BOLEANO) {
            types.put(ctx, Types.BOLEANO);
        }
        else {
            types.put(ctx, Types.ERRO);
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": operador 'e' eh invalido entre " + t1 + " e " + t2 + "\n");
            this.hasTypeCheckingErrors = true;
        }
    }

    @Override
    public void exitOr(TugaParser.OrContext ctx) {
        Types t1 = types.get(ctx.expr(0));
        Types t2 = types.get(ctx.expr(1));
        if (t1 == Types.BOLEANO && t2 == Types.BOLEANO) {
            types.put(ctx, Types.BOLEANO);
        }
        else {
            types.put(ctx, Types.ERRO);
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": operador 'ou' eh invalido entre " + t1 + " e " + t2 + "\n");
            this.hasTypeCheckingErrors = true;
        }
    }

    @Override
    public void exitEqualDiff(TugaParser.EqualDiffContext ctx) {
        Types t1 = types.get(ctx.expr(0));
        Types t2 = types.get(ctx.expr(1));

        String edOp = ctx.op.getText();

        if (t1 == Types.BOLEANO && t2 == Types.BOLEANO) {
            types.put(ctx, Types.BOLEANO);
        }
        else if ((t1 == Types.REAL && t2 != Types.PALAVRAS && t2 != Types.BOLEANO && t2 != Types.ERRO) ||
                (t2 == Types.REAL  && t1 != Types.PALAVRAS && t1 != Types.BOLEANO && t1 != Types.ERRO)) {
            types.put(ctx, Types.BOLEANO);
        }
        else if(t1 == Types.INTEIRO && t2 == Types.INTEIRO) {
            types.put(ctx, Types.BOLEANO);
        }
        else if((t1 == Types.PALAVRAS && t2 != Types.ERRO)  || (t2 ==  Types.PALAVRAS && t1 != Types.ERRO))
            types.put(ctx, Types.BOLEANO);
        else {
            types.put(ctx, Types.ERRO);
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": operador '" + edOp + "' eh invalido entre " + t1 + " e " + t2 + "\n");
            this.hasTypeCheckingErrors = true;
        }
    }

    @Override
    public void exitPow(TugaParser.PowContext ctx) {
        Types t1 = types.get(ctx.expr(0));
        Types t2 = types.get(ctx.expr(1));

        if(t1 == Types.REAL || t2 == Types.REAL)
            types.put(ctx, Types.REAL);
        else if (t1 == Types.INTEIRO && t2 == Types.INTEIRO)
            types.put(ctx, Types.INTEIRO);
        else {
            types.put(ctx, Types.ERRO);
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": operador '^' eh invalido entre " + t1 + " e " + t2 + "\n");
            this.hasTypeCheckingErrors = true;
        }
    }
}
