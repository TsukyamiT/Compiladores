package CodeGenerator;

import java.awt.*;
import java.io.*;
import java.lang.constant.ConstantDesc;
import java.util.*;
import java.util.List;

import Tuga.*;
import TypeCheck.MyType;
import TypeCheck.Types;
import VM.OpCode;
import VM.Instruction.*;
import org.antlr.v4.runtime.tree.ParseTreeProperty;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

public class CodeGen extends TugaBaseVisitor<Void> {

    // the target code
    private final ArrayList<Instruction> code = new ArrayList<>();
    private final ArrayList<Constant> constantPool = new ArrayList<>();
    private final ParseTreeProperty<Types> typer;
    private final ArrayList<String> variableList = new ArrayList<>();
    private final HashMap<String, Types> variableTypes = new HashMap<>();


    public CodeGen(ParseTreeProperty<Types> typer){
        this.typer = typer;
    }
   // private final HashSet<>

    // stat: expr NEWLINE;
    @Override
    public Void visitEscreve(TugaParser.EscreveContext ctx) {
        visit(ctx.expr());
        Types t;
        //if(variableList.contains(ctx.expr().getText()))
           // t = variableTypes.get(ctx.expr().getText());
       // else
            t = typer.get(ctx.expr());


        if(t == Types.INTEIRO)
            emit(OpCode.iprint);
        else if (t == Types.REAL)
            emit(OpCode.dprint);
        else if (t == Types.PALAVRAS)
            emit(OpCode.sprint);
        else if(t == Types.BOLEANO)
            emit(OpCode.bprint);
        return null;
    }

    @Override
    public Void visitAfectacao(TugaParser.AfectacaoContext ctx) {
        visit(ctx.VARIABLE());
        String var = ctx.VARIABLE().getText();
        int n = variableList.indexOf(var);
        if(n == -1)
            return null;

        visit(ctx.expr());
        Types t1 = variableTypes.get(var);
        //System.out.println(t1.toString());
        Types t2 = typer.get(ctx.expr());
        //System.out.println(t2.toString());
        if(Types.isAssignable(t1, t2))
            emit(OpCode.gstore, n);

        return null;
    }

    @Override
    public Void visitBloco(TugaParser.BlocoContext ctx) {
        List<TugaParser.StatContext> a = ctx.stat();
        for (int i = 0; i < a.size(); i++) {
            visit(a.get(i));
        }
        return null;
    }

    @Override
    public Void visitDeclaracao(TugaParser.DeclaracaoContext ctx) {
        visit(ctx.varlist());
        visit(ctx.tipo());

        String[] varList = ctx.varlist().getText().split(",");
        Types type = Types.getTypeFromString(ctx.tipo().getText());
        for (String var : varList) {
            if (!variableList.contains(var)) {
                variableList.add(var);
                variableTypes.put(var, type);
            }
        }
        emit(OpCode.galloc, varList.length);
        return null;
    }

    @Override
    public Void visitVariable(TugaParser.VariableContext ctx) {
        String var = ctx.VARIABLE().getText();
        int n = variableList.indexOf(var);
        if (n == -1) {
            return null;
        }

        emit(OpCode.gload, n);

        return null;
    }

    @Override
    public Void visitEnquanto(TugaParser.EnquantoContext ctx) {
        int loopStart = code.size();
        visit(ctx.expr());
        Types t1 = typer.get(ctx.expr());
        if(t1 == Types.BOLEANO)
        {
            int jumpfIndex = code.size();
            emit(OpCode.jumpf, -1);
            visit(ctx.stat());
            emit(OpCode.jump, loopStart);
            int loopEnd = code.size();
            ((Instruction1Arg) code.get(jumpfIndex)).setArg(loopEnd);
        }
        return null;
    }


    @Override
    public Void visitSeSenao(TugaParser.SeSenaoContext ctx) {
        visit(ctx.expr());
        Types t1 = typer.get(ctx.expr());
        if(t1 == Types.BOLEANO){
            int jumpfIndex = code.size();
            emit(OpCode.jumpf, -1);
            visit(ctx.stat(0));

            if(ctx.stat().size() > 1) {
                int jumpIndex = code.size();
                emit(OpCode.jump, -1);  // Placeholder
                int elseStart = code.size();
                ((Instruction1Arg) code.get(jumpfIndex)).setArg(elseStart);
                visit(ctx.stat(1)); // else block
                int end = code.size();
                ((Instruction1Arg) code.get(jumpIndex)).setArg(end);
            }
            else {
                int end = code.size();
                ((Instruction1Arg) code.get(jumpfIndex)).setArg(end);
            }
        }
        return null;
    }

    @Override
    public Void visitVazia(TugaParser.VaziaContext ctx) {
        return null;
    }













    // expr: '-' expr                          # Uminus
    @Override
    public Void visitUminus(TugaParser.UminusContext ctx) {
        visit(ctx.expr());
        Types t = typer.get(ctx.expr());
        if("-".equals(ctx.op.getText())) {
            if (t == Types.INTEIRO)
                emit(OpCode.iuminus);
            else if(t == Types.REAL)
                emit(OpCode.duminus);
        }
        else if(t == Types.BOLEANO && "nao".equals(ctx.op.getText()))
            emit(OpCode.not);
        return null;
    }
    @Override
    public Void visitPow(TugaParser.PowContext ctx){
        visit(ctx.expr(0)); // Base
        visit(ctx.expr(1)); // Expoente

        emit(OpCode.ipow);
        return null;
    }

    // expr: expr op=('*'|'/') expr            # MulDiv
    @Override public Void visitMulDiv(TugaParser.MulDivContext ctx) {
        Types t1 = typer.get(ctx.expr(0));
        Types t2 = typer.get(ctx.expr(1));

        visit(ctx.expr(0));
        if(t1 == Types.INTEIRO && t2 == Types.REAL)
            emit(OpCode.itod);
        visit(ctx.expr(1));
        if(t2 == Types.INTEIRO && t1 == Types.REAL)
            emit(OpCode.itod);


        if ("*".equals(ctx.op.getText())) {
            if (t1 == Types.INTEIRO) {
                if (t2 == Types.INTEIRO)
                    emit(OpCode.imult);
                else
                    emit(OpCode.dmult);
            }
            else
                emit(OpCode.dmult);
        }
        else if("/".equals(ctx.op.getText())) // must be /
        {
            if (t1 == Types.INTEIRO) {
                if (t2 == Types.INTEIRO)
                    emit(OpCode.idiv);
                else
                    emit(OpCode.ddiv);
            }
            else if(t1 == Types.REAL)
                emit(OpCode.ddiv);
        }
        else if("%".equals(ctx.op.getText()))
            emit(OpCode.imod);
        return null;
    }

    // expr: expr op=('+'|'-') expr            # AddSub
    @Override public Void visitAddSub(TugaParser.AddSubContext ctx) {
        Types t1 = typer.get(ctx.expr(0));
        Types t2 = typer.get(ctx.expr(1));

        visit(ctx.expr(0));
        if(t1 == Types.INTEIRO && t2 == Types.REAL)
            emit(OpCode.itod);
        else if (t1 == Types.REAL && t2 == Types.PALAVRAS)
            emit(OpCode.dtos);
        else if (t1 == Types.INTEIRO && t2 == Types.PALAVRAS)
            emit(OpCode.itos);
        else if (t1 == Types.BOLEANO && t2 == Types.PALAVRAS)
            emit(OpCode.btos);

        visit(ctx.expr(1));
        if(t2 == Types.INTEIRO && t1 == Types.REAL)
            emit(OpCode.itod);
        else if (t2 == Types.REAL && t1 == Types.PALAVRAS)
            emit(OpCode.dtos);
        else if (t2 == Types.INTEIRO && t1 == Types.PALAVRAS)
            emit(OpCode.itos);
        else if (t2 == Types.BOLEANO && t1 == Types.PALAVRAS)
            emit(OpCode.btos);

        if ("+".equals(ctx.op.getText())) {
            if (t1 == Types.PALAVRAS || t2 == Types.PALAVRAS) {
                emit(OpCode.sconcat);
            }
            else if (t1 == Types.REAL || t2 == Types.REAL) {
                emit(OpCode.dadd);
            }
            else if(t1 == Types.INTEIRO && t2 == Types.INTEIRO){
                emit(OpCode.iadd);
            }
        } else {
            if (t1 == Types.REAL || t2 == Types.REAL) {
                emit(OpCode.dsub);
            } else if(t1 == Types.INTEIRO || t2 == Types.INTEIRO){
                emit(OpCode.isub);
            }
        }
        return null;
    }

    // expr: INT                           # Int
    @Override public Void visitInt(TugaParser.IntContext ctx) {
        emit(OpCode.iconst, Integer.parseInt(ctx.INT().getText()));
        return null;
    }

    // expr:  '(' expr ')'                      # Parens
    @Override public Void visitParens(TugaParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Void visitDouble(TugaParser.DoubleContext ctx){
        emit(OpCode.dconst, Double.valueOf(ctx.DOUBLE().getText()));
        return null;
    }

    @Override
    public Void visitString(TugaParser.StringContext ctx){
        String rawString = ctx.STRING().getText();
        String cleanedString = rawString.substring(1, rawString.length() - 1); // remove aspas
        emit(OpCode.sconst, cleanedString);
        return null;
    }

    @Override
    public Void visitRelacional(TugaParser.RelacionalContext ctx){
        TugaParser.ExprContext expr1 = ctx.expr(0);
        TugaParser.ExprContext expr2 = ctx.expr(1);

        Types t1 = typer.get(expr1);
        Types t2 = typer.get(expr2);

        if (">".equals(ctx.op.getText()) || ">=".equals(ctx.op.getText())) {
            visit(expr2);
            if(t2 == Types.INTEIRO && t1 == Types.REAL)
                emit(OpCode.itod);

            visit(expr1);
            if(t1 == Types.INTEIRO && t2 == Types.REAL)
                emit(OpCode.itod);
        } else {
            visit(expr1);
            if(t1 == Types.INTEIRO && t2 == Types.REAL)
                emit(OpCode.itod);

            visit(expr2);
            if(t2 == Types.INTEIRO && t1 == Types.REAL)
                emit(OpCode.itod);
        }


        if((t1 != Types.PALAVRAS && t1 != Types.BOLEANO && t1 != Types.ERRO) ||
                (t2 != Types.PALAVRAS && t2 != Types.BOLEANO && t2 != Types.ERRO)){
            if ("<".equals(ctx.op.getText()) || ">".equals(ctx.op.getText())) {
                if (t1 == Types.INTEIRO && t2 == Types.INTEIRO)
                    emit(OpCode.ilt);
                else if (t1 == Types.REAL || t2 == Types.REAL)
                    emit(OpCode.dlt);
            } else if("<=".equals(ctx.op.getText()) || ">=".equals(ctx.op.getText())) {
                if (t1 == Types.INTEIRO && t2 == Types.INTEIRO)
                    emit(OpCode.ileq);
                else if(t1 == Types.REAL || t2 == Types.REAL)
                    emit(OpCode.dleq);
            }
        }
        return null;
    }

    @Override
    public Void visitEqualDiff(TugaParser.EqualDiffContext ctx){
        Types t1 = typer.get(ctx.expr(0));
        Types t2 = typer.get(ctx.expr(1));

        visit(ctx.expr(0));
        if(t1 == Types.INTEIRO && t2 == Types.REAL)
            emit(OpCode.itod);

        visit(ctx.expr(1));
        if(t2 == Types.INTEIRO && t1 == Types.REAL)
            emit(OpCode.itod);

        if ("igual".equals(ctx.op.getText())) {
            if (t1 == Types.BOLEANO && t2 == Types.BOLEANO)
                emit(OpCode.beq);
            else if(t1 == Types.INTEIRO && t2 == Types.INTEIRO)
                emit(OpCode.ieq);
            else if(t1 == Types.REAL && t2 == Types.REAL)
                emit(OpCode.deq);
            else if(t1 == Types.PALAVRAS || t2 ==  Types.PALAVRAS)
                emit(OpCode.seq);
        }
        else if("diferente".equals(ctx.op.getText())) {
            if (t1 == Types.BOLEANO && t2 == Types.BOLEANO)
                emit(OpCode.bneq);
            else if(t1 == Types.INTEIRO && t2 == Types.INTEIRO)
                emit(OpCode.ineq);
            else if(t1 == Types.REAL && t2 == Types.REAL)
                emit(OpCode.dneq);
            else if(t1 == Types.PALAVRAS || t2 ==  Types.PALAVRAS)
                emit(OpCode.sneq);
        }

        return null;
    }

    @Override
    public Void visitAnd(TugaParser.AndContext ctx){
        visit(ctx.expr(0));
        visit(ctx.expr(1));
        Types t1 = typer.get(ctx.expr(0));
        Types t2 = typer.get(ctx.expr(1));
        if (t1 == Types.BOLEANO) {
            if (t2 == Types.BOLEANO)
                emit(OpCode.and);
        }
        return null;
    }

    @Override
    public Void visitOr(TugaParser.OrContext ctx){
        visit(ctx.expr(0));
        visit(ctx.expr(1));
        Types t1 = typer.get(ctx.expr(0));
        Types t2 = typer.get(ctx.expr(1));
        if (t1 == Types.BOLEANO) {
            if (t2 == Types.BOLEANO)
                emit(OpCode.or);
        }
        return null;
    }

    @Override
    public Void visitTrueFalse(TugaParser.TrueFalseContext ctx){
        if ("verdadeiro".equals(ctx.op.getText()))
            emit(OpCode.tconst);
        else // must be -
            emit(OpCode.fconst);
        return null;
    }

    @Override
    public Void visitProg(TugaParser.ProgContext ctx){
        int cn = ctx.getChildCount();
        for(int i = 0; i < cn; i++){
            if (ctx.stat(i) != null) {
                visit(ctx.stat(i));  // Visita cada declaração de "stat" se não for nulo
            }
        }
        emit(OpCode.halt);
        return null;
    }

   /*
        Utility functions
    */

    public void emit(OpCode opc) {
        code.add( new Instruction(opc) );
    }

    public void emit(OpCode opc, int val) {
        code.add( new Instruction1Arg(opc, val) );
    }

    public void emit(OpCode opc, double val){
        Constant cts = new Constant(Types.REAL, val);
        int index = constantPool.indexOf(cts);

        if (index == -1) {
            index = constantPool.size();
            constantPool.add(cts);
        }

        code.add(new Instruction1Arg(opc, index));
    }

    public void emit(OpCode opc, String val) {
        Constant cts = new Constant(Types.PALAVRAS, val);
        int index = constantPool.indexOf(cts);

        if (index == -1) {
            index = constantPool.size();
            constantPool.add(cts);
        }

        code.add(new Instruction1Arg(opc, index));
    }
    



    // dump the code to the screen in "assembly" format
    public void dumpCode() {
        System.out.println("*** Constant pool ***");
        for (int i = 0; i < constantPool.size(); i++) {
            if(constantPool.get(i).getValue() instanceof String)
                System.out.println(i + ": \"" + constantPool.get(i).getValue() + "\"");
            else
                System.out.println(i + ": " + constantPool.get(i).getValue());
        }

        System.out.println("*** Instructions ***");
        for (int i=0; i< code.size(); i++)
            System.out.println( i + ": " + code.get(i) );
    }

    // save the generated bytecodes to file filename
    public void saveBytecodes(String filename) throws IOException {
        try ( DataOutputStream dout =
                      new DataOutputStream(new FileOutputStream(filename)) ) {
            dout.writeInt(constantPool.size());
            for (Constant ct : constantPool) {
                ct.writeTo(dout);
            }
            for (Instruction inst : code)   // the instructions
                inst.writeTo(dout);
           // System.out.println("Saving the bytecodes to " + filename);
        }
        catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
