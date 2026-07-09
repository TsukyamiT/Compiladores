package TypeCheck;

import Tuga.TugaBaseListener;
import Tuga.TugaParser;
import VM.OpCode;
import org.antlr.v4.runtime.tree.ParseTreeProperty;

import java.lang.reflect.Type;

public class TypeChecker extends TugaBaseListener {
    public final ParseTreeProperty<Types> types = new ParseTreeProperty<>();
    private boolean hasTypeCheckingErrors = false;

    public boolean hasTypeCheckingErrors() {
        return this.hasTypeCheckingErrors;
    }
    @Override
    public void exitStat(TugaParser.StatContext ctx){
        Types t = types.get(ctx.expr());
        types.put(ctx, t);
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
                this.hasTypeCheckingErrors = true;
            }
        }
        else if(t == Types.BOLEANO && "nao".equals(ctx.op.getText()))
            types.put(ctx, t);
        else {
            types.put(ctx, Types.ERRO);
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
                types.put(ctx, Types.REAL); // se algum for real → soma double
            } else if (t1 == Types.INTEIRO && t2 == Types.INTEIRO) {
                types.put(ctx, Types.INTEIRO); // soma inteira
            } else {
                types.put(ctx, Types.ERRO);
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
                this.hasTypeCheckingErrors = true;
            }
        }
        else if("%".equals(ctx.op.getText()) && t1 == Types.INTEIRO && t2 == Types.INTEIRO){
            types.put(ctx, Types.INTEIRO);
        }
    }

    @Override
    public void exitRelacional(TugaParser.RelacionalContext ctx) {
        Types t1 = types.get(ctx.expr(0));
        Types t2 = types.get(ctx.expr(1));

        if (t1.isNumber() && t2.isNumber())
            types.put(ctx, Types.BOLEANO);
        else {
            types.put(ctx, Types.ERRO);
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
            this.hasTypeCheckingErrors = true;
        }
    }

    @Override
    public void exitEqualDiff(TugaParser.EqualDiffContext ctx) {
        Types t1 = types.get(ctx.expr(0));
        Types t2 = types.get(ctx.expr(1));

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
            this.hasTypeCheckingErrors = true;
        }
    }
}
