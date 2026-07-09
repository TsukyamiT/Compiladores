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

public class CodeGen2 extends TugaBaseVisitor<Void> {

    // the target code
    private final ArrayList<Instruction> code = new ArrayList<>();
    private final ArrayList<Constant> constantPool = new ArrayList<>();
    private final ParseTreeProperty<Types> typer;
    private final ArrayList<String> variableList = new ArrayList<>();
    private final HashMap<String, Types> variableTypes = new HashMap<>();
    private final HashMap<String, FunctionInfo> functions = new HashMap<>();

    // Track local variable information across nested scopes
    private final Deque<Map<String, LocalVarInfo>> scopeStack = new ArrayDeque<>();
    private int currentLocalOffset = 2;
    private boolean insideFunction = false;
    private FunctionInfo currentFunction = null;

    // Class to store local variable information
    private static class LocalVarInfo {
        public int offset;
        public Types type;

        public LocalVarInfo(int offset, Types type) {
            this.offset = offset;
            this.type = type;
        }
    }

    public CodeGen2(ParseTreeProperty<Types> typer){
        this.typer = typer;
    }

    @Override
    public Void visitEscreve(TugaParser.EscreveContext ctx) {
        visit(ctx.expr());
        Types t = typer.get(ctx.expr());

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
        String var = ctx.VARIABLE().getText();

        // First check in all scopes from innermost to outermost
        LocalVarInfo localVarInfo = findLocalVar(var);
        if (localVarInfo != null) {
            visit(ctx.expr());

            // Auto conversion from int to real if needed
            Types exprType = typer.get(ctx.expr());
            if (exprType == Types.INTEIRO && localVarInfo.type == Types.REAL) {
                emit(OpCode.itod);
            }

            emit(OpCode.lstore, localVarInfo.offset);
            return null;
        }

        // If not found locally, check global variables
        int n = variableList.indexOf(var);
        if (n != -1) {
            visit(ctx.expr());

            // Auto conversion from int to real if needed
            Types exprType = typer.get(ctx.expr());
            if (exprType == Types.INTEIRO && variableTypes.get(var) == Types.REAL) {
                emit(OpCode.itod);
            }

            emit(OpCode.gstore, n);
        }

        return null;
    }

    @Override
    public Void visitBloco(TugaParser.BlocoContext ctx) {
        // Push a new scope
        scopeStack.push(new HashMap<>());

        // Count local variables to allocate
        int localVarsCount = 0;
        /*if (ctx.block().declaracao() != null) {
            for (TugaParser.DeclaracaoContext decl : ctx.block().declaracao()) {
                String[] varNames = decl.varList().getText().split(",");
                localVarsCount += varNames.length;
            }
        }*/

        // Allocate space for local variables
        if (localVarsCount > 0) {
            emit(OpCode.lalloc, localVarsCount);
        }

        // Process declarations first
        /*if (ctx.block().declaracao() != null) {
            for (TugaParser.DeclaracaoContext decl : ctx.block().stat()) {
                visit(decl);
            }
        }*/

        // Process statements
        for (TugaParser.StatContext stat : ctx.block().stat()) {
            visit(stat);
        }

        // If we have local variables, pop them
        if (localVarsCount > 0) {
            emit(OpCode.pop, localVarsCount);
        }

        // Pop the scope
        scopeStack.pop();

        return null;
    }

    @Override
    public Void visitDeclaracao(TugaParser.DeclaracaoContext ctx) {
        String[] varList = ctx.varList().getText().split(",");
        Types type = Types.getTypeFromString(ctx.tipo().getText());
        Map<String, LocalVarInfo> currentScope = scopeStack.peek();

        for (int i = 0; i < varList.length; i++) {
            String var = varList[i].trim();
            currentScope.put(var, new LocalVarInfo(currentLocalOffset, type));
            currentLocalOffset++;
        }
        emit(OpCode.lalloc, varList.length);

        return null;
    }

    @Override
    public Void visitGlobalDec(TugaParser.GlobalDecContext ctx) {
        visit(ctx.varList());
        visit(ctx.tipo());

        String[] varList = ctx.varList().getText().split(",");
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

        // First check local variable scopes
        LocalVarInfo localVarInfo = findLocalVar(var);
        if (localVarInfo != null) {
            emit(OpCode.lload, localVarInfo.offset);
            return null;
        }

        // If not found locally, check global variables
        int n = variableList.indexOf(var);
        if (n != -1) {
            emit(OpCode.gload, n);
        }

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

    @Override
    public Void visitFunction(TugaParser.FunctionContext ctx) {
        String funcName = ctx.VARIABLE().getText();
        boolean isVoid = ctx.tipo() == null;
        Types returnType = isVoid ? Types.VAZIO : Types.getTypeFromString(ctx.tipo().getText());

        List<Types> paramTypes = new ArrayList<>();
        List<String> paramNames = new ArrayList<>();

        if (ctx.paramList() != null) {
            for (TugaParser.ParamContext p : ctx.paramList().param()) {
                String paramName = p.VARIABLE().getText();
                Types paramType = Types.getTypeFromString(p.tipo().getText());

                paramNames.add(paramName);
                paramTypes.add(paramType);
            }
        }

        int funcAddress = code.size();

        FunctionInfo info = new FunctionInfo(funcName, returnType, paramTypes, funcAddress, isVoid);
        functions.put(funcName, info);

        // Save current function info
        FunctionInfo previousFunction = currentFunction;
        currentFunction = info;
        insideFunction = true;

        // Create a new scope for function parameters and local variables
        scopeStack.push(new HashMap<>());
        currentLocalOffset = 2;

        // Add parameters to scope with negative offsets
        for (int i = 0; i < paramNames.size(); i++) {
            scopeStack.peek().put(paramNames.get(i), new LocalVarInfo(-(paramNames.size()-i), paramTypes.get(i)));
        }

        visit(ctx.block());

        // Add an implicit return if function is void and doesn't have a return statement
        if (isVoid && code.get(code.size()-1).getOpCode() != OpCode.ret) {
            emit(OpCode.ret, paramNames.size());
        }

        // Pop the function scope
        scopeStack.pop();

        // Restore previous function context
        currentFunction = previousFunction;
        insideFunction = currentFunction != null;
        currentLocalOffset = 2;

        return null;
    }

    @Override
    public Void visitFuncCallExpr(TugaParser.FuncCallExprContext ctx) {
        String fname = ctx.VARIABLE().getText();
        FunctionInfo info = functions.get(fname);

        if (info != null) {
            List<TugaParser.ExprContext> args = ctx.argList() != null ? ctx.argList().expr() : new ArrayList<>();

            // Push arguments onto the stack in order
            for (int i = 0; i < args.size(); i++) {
                visit(args.get(i));

                // Handle type conversion for arguments
                Types argType = typer.get(args.get(i));
                Types paramType = info.paramTypes.get(i);

                if (argType == Types.INTEIRO && paramType == Types.REAL) {
                    emit(OpCode.itod);
                }
            }

            emit(OpCode.call, info.address);
        }

        return null;
    }

    @Override
    public Void visitFuncCallStat(TugaParser.FuncCallStatContext ctx) {
        String fname = ctx.VARIABLE().getText();
        FunctionInfo info = functions.get(fname);

        if (info != null) {
            List<TugaParser.ExprContext> args = ctx.argList() != null ? ctx.argList().expr() : new ArrayList<>();

            // Push arguments onto the stack in order
            for (int i = 0; i < args.size(); i++) {
                visit(args.get(i));

                // Handle type conversion for arguments
                Types argType = typer.get(args.get(i));
                Types paramType = info.paramTypes.get(i);

                if (argType == Types.INTEIRO && paramType == Types.REAL) {
                    emit(OpCode.itod);
                }
            }

            emit(OpCode.call, info.address);

            // If function returns a value but we're in a statement context, we need to pop it
            if (!info.isVoid) {
                emit(OpCode.pop, 1);
            }
        }

        return null;
    }

    @Override
    public Void visitRetorna(TugaParser.RetornaContext ctx) {
        if (ctx.expr() != null) {
            visit(ctx.expr());

            // Handle type conversion for return value
            Types exprType = typer.get(ctx.expr());
            if (exprType == Types.INTEIRO && currentFunction.returnType == Types.REAL) {
                emit(OpCode.itod);
            }

            emit(OpCode.retval, currentFunction.paramTypes.size());
        } else {
            emit(OpCode.ret, currentFunction.paramTypes.size());
        }
        return null;
    }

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

    @Override
    public Void visitMulDiv(TugaParser.MulDivContext ctx) {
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

    @Override
    public Void visitAddSub(TugaParser.AddSubContext ctx) {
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

    @Override
    public Void visitInt(TugaParser.IntContext ctx) {
        emit(OpCode.iconst, Integer.parseInt(ctx.INT().getText()));
        return null;
    }

    @Override
    public Void visitParens(TugaParser.ParensContext ctx) {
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
        // Process global variable declarations
        for (TugaParser.GlobalDecContext decl : ctx.globalDec()) {
            visit(decl);  // Process galloc and add to table
        }

        // Add call to main function (principal)
        emit(OpCode.call, -1);  // Will be updated later
        emit(OpCode.halt);

        // Generate code for all functions
        for (TugaParser.FunctionContext func : ctx.function()) {
            visit(func);
        }

        // Update main function call
        FunctionInfo mainFunc = functions.get("principal");
        if (mainFunc != null) {
            ((Instruction1Arg) code.get(0)).setArg(mainFunc.address);
        } else {
            System.err.println("Erro: função principal() não foi declarada.");
            System.exit(1);
        }

        return null;
    }

    /*
     * Helper method to find a local variable in any scope
     */
    private LocalVarInfo findLocalVar(String varName) {
        for (Map<String, LocalVarInfo> scope : scopeStack) {
            LocalVarInfo info = scope.get(varName);
            if (info != null) {
                return info;
            }
        }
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
        try (DataOutputStream dout = new DataOutputStream(new FileOutputStream(filename))) {
            dout.writeInt(constantPool.size());
            for (Constant ct : constantPool) {
                ct.writeTo(dout);
            }
            for (Instruction inst : code)   // the instructions
                inst.writeTo(dout);
        }
        catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}