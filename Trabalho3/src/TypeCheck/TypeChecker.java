package TypeCheck;

import Tuga.TugaBaseListener;
import Tuga.TugaParser;
import VM.OpCode;
import org.antlr.v4.runtime.tree.ParseTreeProperty;

import java.lang.reflect.Type;
import java.util.*;

public class TypeChecker extends TugaBaseListener {
    public final ParseTreeProperty<Types> types = new ParseTreeProperty<>();
    private final HashMap<String, Types> symbolTable = new HashMap<>();
    private final Deque<HashMap<String, Types>> scopes = new ArrayDeque<>();
    private final HashMap<String, Types> functionReturnTypes = new HashMap<>();
    private final Map<String, List<Types>> functionParamTypes = new HashMap<>();
    private Types currentFunctionReturnType = null;
    private boolean hasTypeCheckingErrors = false;
    private ArrayList<String> checkErrors = new ArrayList<>();

    public boolean hasTypeCheckingErrors() {
        return this.hasTypeCheckingErrors;
    }

    public ArrayList<String> getCheckErrors() {
        return checkErrors;
    }

    private Types resolve(String name) {
        for (HashMap<String, Types> scope : scopes) {
            if (scope.containsKey(name)) return scope.get(name);
        }
        return null;
    }

    @Override
    public void exitEscreve(TugaParser.EscreveContext ctx) {
        Types t = types.get(ctx.expr());
        types.put(ctx, t);
    }

    @Override
    public void exitAfectacao(TugaParser.AfectacaoContext ctx) {
        String varName = ctx.VARIABLE().getText();
        Types varType = resolve(varName);
        Types exprType = ctx.expr() instanceof TugaParser.FuncCallExprContext ?
                functionReturnTypes.get(((TugaParser.FuncCallExprContext) ctx.expr()).VARIABLE().getText()) :
                types.get(ctx.expr());

        if(functionReturnTypes.containsKey(varName)) {
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": '" + varName + "' nao eh variavel\n");
            types.put(ctx, Types.ERRO);
            hasTypeCheckingErrors = true;
        }
        else if ((ctx.expr() instanceof TugaParser.VariableContext &&
                functionReturnTypes.containsKey(ctx.expr().getText()))) {
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": '" + ctx.expr().getText() + "' nao eh variavel\n");
            types.put(ctx, Types.ERRO);
            hasTypeCheckingErrors = true;
        }
        else if (!Types.isAssignable(varType, exprType) && exprType != null) {
            if(exprType != Types.ERRO){
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": operador '<-' eh invalido entre " + varType + " e " + exprType + "\n");
                types.put(ctx, Types.ERRO);
                hasTypeCheckingErrors = true;
            }
        } else {
            types.put(ctx, varType);
        }
    }

    @Override
    public void exitGlobalDec(TugaParser.GlobalDecContext ctx) {
        Types type = Types.getTypeFromString(ctx.tipo().getText());

        for (var var : ctx.varList().VARIABLE()) {
            String varName = var.getText();

            if (symbolTable.containsKey(varName)) {
                checkErrors.add("erro na linha " + var.getSymbol().getLine() +
                        ": '" + varName + "' ja foi declarado\n");
                hasTypeCheckingErrors = true;
            } else {
                symbolTable.put(varName, type);
                types.put(var, type);
            }
        }
    }

    @Override
    public void enterProg(TugaParser.ProgContext ctx) {
        for(TugaParser.FunctionContext function : ctx.function()) {
            String name = function.VARIABLE().getText();

            Types returnType = (function.tipo() != null)
                    ? Types.getTypeFromString(function.tipo().getText())
                    : Types.VAZIO;

            functionReturnTypes.put(name, returnType);

            List<Types> paramTypes = new ArrayList<>();
            if (function.paramList() != null) {
                for (TugaParser.ParamContext p : function.paramList().param()) {
                    paramTypes.add(Types.getTypeFromString(p.tipo().getText()));
                }
            }
            functionParamTypes.putIfAbsent(name, paramTypes);
        }
    }

    @Override
    public void exitProg(TugaParser.ProgContext ctx) {
        List<TugaParser.FunctionContext> functions = ctx.function();
        boolean foundMain = false;
        String line = "";
        for (TugaParser.FunctionContext function : functions) {
            if(function.VARIABLE().getText().equals("principal"))
                foundMain = true;
        }
        if(!foundMain) {
            line = ctx.getStop().getLine() + "";
            checkErrors.add("erro na linha " + line + ": falta funcao principal()\n");
            hasTypeCheckingErrors = true;
        }
    }

    @Override
    public void exitDeclaracao(TugaParser.DeclaracaoContext ctx) {
        Types type = Types.getTypeFromString(ctx.tipo().getText());
        HashMap<String, Types> scope = scopes.peek();

        for (var var : ctx.varList().VARIABLE()) {
            String varName = var.getText();
            if (scope.containsKey(varName) || symbolTable.containsKey(varName)) {
                checkErrors.add("erro na linha " + var.getSymbol().getLine() +
                        ": '" + varName + "' ja foi declarado\n");
                hasTypeCheckingErrors = true;
            } else {
                scope.put(varName, type);
                types.put(var, type);
            }
        }
    }

    @Override
    public void exitEnquanto(TugaParser.EnquantoContext ctx) {
        Types type = types.get(ctx.expr());
        if (type != Types.BOLEANO) {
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
        Types type = resolve(varName);

        if (type == null && !functionReturnTypes.containsKey(varName)) {
            checkErrors.add("erro na linha " + ctx.getStart().getLine() + ": variavel '" +
                    varName + "' nao foi declarado\n");
            hasTypeCheckingErrors = true;
        }
        else {
            types.put(ctx, type);
        }
    }

    @Override
    public void exitFuncCallExpr(TugaParser.FuncCallExprContext ctx) {
        String name = ctx.VARIABLE().getText();

        if (!functionReturnTypes.containsKey(name)) {
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": '" + name + "' nao foi declarado\n");
            types.put(ctx, Types.ERRO);
            hasTypeCheckingErrors = true;
            return;
        }

        List<TugaParser.ExprContext> args = ctx.argList() != null ? ctx.argList().expr() : new ArrayList<>();
        List<Types> expectedParams = functionParamTypes.get(name);

        if (args.size() != expectedParams.size()) {
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": '" + name + "' requer " + expectedParams.size() + " argumentos\n");
            types.put(ctx, Types.ERRO);
            hasTypeCheckingErrors = true;
            return;
        }

        for (int i = 0; i < args.size(); i++) {
            Types actual = types.get(args.get(i));
            Types expected = expectedParams.get(i);

            if (actual == null) {
                types.put(ctx, Types.ERRO);
                hasTypeCheckingErrors = true;
                return;
            }

            if (!Types.isAssignable(expected, actual)) {
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": '" + actual + "' devia ser do tipo " + expected + "\n");
                types.put(ctx, Types.ERRO);
                hasTypeCheckingErrors = true;
                return;
            }
        }

        types.put(ctx, functionReturnTypes.get(name));
    }

    @Override
    public void enterFunction(TugaParser.FunctionContext ctx) {
        String functionName = ctx.VARIABLE().getText();

        if (ctx.getParent() instanceof TugaParser.ProgContext) {
            boolean isDuplicate = false;

            for (TugaParser.FunctionContext otherFunc : ((TugaParser.ProgContext) ctx.getParent()).function()) {
                if (otherFunc != ctx &&
                        otherFunc.VARIABLE().getText().equals(functionName) &&
                        ctx.getStart().getLine() > otherFunc.getStart().getLine()) {
                    isDuplicate = true;
                    break;
                }
            }

            if (symbolTable.containsKey(functionName)) {
                isDuplicate = true;
            }

            if (isDuplicate) {
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": '" + functionName + "' ja foi declarado\n");
                hasTypeCheckingErrors = true;
            }
        }

        HashMap<String, Types> scope = new HashMap<>();

        if (ctx.paramList() != null) {
            for (TugaParser.ParamContext param : ctx.paramList().param()) {
                String varName = param.VARIABLE().getText();
                Types type = Types.getTypeFromString(param.tipo().getText());
                scope.put(varName, type);
            }
        }

        scopes.push(scope);

        currentFunctionReturnType = ctx.tipo() != null
                ? Types.getTypeFromString(ctx.tipo().getText())
                : Types.VAZIO;
    }

    @Override
    public void exitFuncCallStat(TugaParser.FuncCallStatContext ctx) {
        String name = ctx.VARIABLE().getText();

        if (!functionReturnTypes.containsKey(name)) {
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": função '" + name + "' nao foi declarado\n");
            hasTypeCheckingErrors = true;
            return;
        }

        if (functionReturnTypes.get(name) != Types.VAZIO) {
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": valor de '" + name + "' tem de ser atribuido a uma variavel\n");
            hasTypeCheckingErrors = true;
        }

        List<TugaParser.ExprContext> args = ctx.argList() != null ? ctx.argList().expr() : new ArrayList<>();
        List<Types> expectedParams = functionParamTypes.get(name);

        for (int i = 0; i < args.size(); i++) {
            Types actual = types.get(args.get(i));
            Types expected = expectedParams.get(i);

            if (actual == null) {
                hasTypeCheckingErrors = true;
                return;
            }

            if (!Types.isAssignable(expected, actual)) {
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": '" + args.get(i).getText() + "' devia ser do tipo " + expected + "\n");
                hasTypeCheckingErrors = true;
                return;
            }
        }
    }


    @Override
    public void exitRetorna(TugaParser.RetornaContext ctx) {
        if (currentFunctionReturnType == null) {
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": 'retorna' fora de função\n");
            hasTypeCheckingErrors = true;
            return;
        }

        if (ctx.expr() != null) {
            Types retType = types.get(ctx.expr());
            if (!Types.isAssignable(currentFunctionReturnType, retType)) {
                checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                        ": tipo de retorno incompatível: esperado " + currentFunctionReturnType +
                        ", encontrado " + retType + "\n");
                hasTypeCheckingErrors = true;
            }
        } else if (currentFunctionReturnType != Types.VAZIO) {
            checkErrors.add("erro na linha " + ctx.getStart().getLine() +
                    ": função espera retorno do tipo " + currentFunctionReturnType + ", mas nao ha valor\n");
            hasTypeCheckingErrors = true;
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
        } else {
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
