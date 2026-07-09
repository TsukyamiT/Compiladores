// Generated from /home/nanashi/Desktop/compiladores/Trabalho3/src/Tuga.g4 by ANTLR 4.13.2
package Tuga;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link TugaParser}.
 */
public interface TugaListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link TugaParser#prog}.
	 * @param ctx the parse tree
	 */
	void enterProg(TugaParser.ProgContext ctx);
	/**
	 * Exit a parse tree produced by {@link TugaParser#prog}.
	 * @param ctx the parse tree
	 */
	void exitProg(TugaParser.ProgContext ctx);
	/**
	 * Enter a parse tree produced by {@link TugaParser#globalDec}.
	 * @param ctx the parse tree
	 */
	void enterGlobalDec(TugaParser.GlobalDecContext ctx);
	/**
	 * Exit a parse tree produced by {@link TugaParser#globalDec}.
	 * @param ctx the parse tree
	 */
	void exitGlobalDec(TugaParser.GlobalDecContext ctx);
	/**
	 * Enter a parse tree produced by {@link TugaParser#function}.
	 * @param ctx the parse tree
	 */
	void enterFunction(TugaParser.FunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link TugaParser#function}.
	 * @param ctx the parse tree
	 */
	void exitFunction(TugaParser.FunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link TugaParser#paramList}.
	 * @param ctx the parse tree
	 */
	void enterParamList(TugaParser.ParamListContext ctx);
	/**
	 * Exit a parse tree produced by {@link TugaParser#paramList}.
	 * @param ctx the parse tree
	 */
	void exitParamList(TugaParser.ParamListContext ctx);
	/**
	 * Enter a parse tree produced by {@link TugaParser#param}.
	 * @param ctx the parse tree
	 */
	void enterParam(TugaParser.ParamContext ctx);
	/**
	 * Exit a parse tree produced by {@link TugaParser#param}.
	 * @param ctx the parse tree
	 */
	void exitParam(TugaParser.ParamContext ctx);
	/**
	 * Enter a parse tree produced by {@link TugaParser#varList}.
	 * @param ctx the parse tree
	 */
	void enterVarList(TugaParser.VarListContext ctx);
	/**
	 * Exit a parse tree produced by {@link TugaParser#varList}.
	 * @param ctx the parse tree
	 */
	void exitVarList(TugaParser.VarListContext ctx);
	/**
	 * Enter a parse tree produced by {@link TugaParser#tipo}.
	 * @param ctx the parse tree
	 */
	void enterTipo(TugaParser.TipoContext ctx);
	/**
	 * Exit a parse tree produced by {@link TugaParser#tipo}.
	 * @param ctx the parse tree
	 */
	void exitTipo(TugaParser.TipoContext ctx);
	/**
	 * Enter a parse tree produced by {@link TugaParser#block}.
	 * @param ctx the parse tree
	 */
	void enterBlock(TugaParser.BlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link TugaParser#block}.
	 * @param ctx the parse tree
	 */
	void exitBlock(TugaParser.BlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link TugaParser#argList}.
	 * @param ctx the parse tree
	 */
	void enterArgList(TugaParser.ArgListContext ctx);
	/**
	 * Exit a parse tree produced by {@link TugaParser#argList}.
	 * @param ctx the parse tree
	 */
	void exitArgList(TugaParser.ArgListContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Escreve}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterEscreve(TugaParser.EscreveContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Escreve}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitEscreve(TugaParser.EscreveContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Declaracao}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterDeclaracao(TugaParser.DeclaracaoContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Declaracao}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitDeclaracao(TugaParser.DeclaracaoContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Afectacao}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterAfectacao(TugaParser.AfectacaoContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Afectacao}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitAfectacao(TugaParser.AfectacaoContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Bloco}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterBloco(TugaParser.BlocoContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Bloco}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitBloco(TugaParser.BlocoContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Enquanto}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterEnquanto(TugaParser.EnquantoContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Enquanto}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitEnquanto(TugaParser.EnquantoContext ctx);
	/**
	 * Enter a parse tree produced by the {@code SeSenao}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterSeSenao(TugaParser.SeSenaoContext ctx);
	/**
	 * Exit a parse tree produced by the {@code SeSenao}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitSeSenao(TugaParser.SeSenaoContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Retorna}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterRetorna(TugaParser.RetornaContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Retorna}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitRetorna(TugaParser.RetornaContext ctx);
	/**
	 * Enter a parse tree produced by the {@code FuncCallStat}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterFuncCallStat(TugaParser.FuncCallStatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code FuncCallStat}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitFuncCallStat(TugaParser.FuncCallStatContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Vazia}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterVazia(TugaParser.VaziaContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Vazia}
	 * labeled alternative in {@link TugaParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitVazia(TugaParser.VaziaContext ctx);
	/**
	 * Enter a parse tree produced by the {@code TrueFalse}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterTrueFalse(TugaParser.TrueFalseContext ctx);
	/**
	 * Exit a parse tree produced by the {@code TrueFalse}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitTrueFalse(TugaParser.TrueFalseContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Variable}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterVariable(TugaParser.VariableContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Variable}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitVariable(TugaParser.VariableContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Or}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterOr(TugaParser.OrContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Or}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitOr(TugaParser.OrContext ctx);
	/**
	 * Enter a parse tree produced by the {@code MulDiv}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterMulDiv(TugaParser.MulDivContext ctx);
	/**
	 * Exit a parse tree produced by the {@code MulDiv}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitMulDiv(TugaParser.MulDivContext ctx);
	/**
	 * Enter a parse tree produced by the {@code AddSub}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterAddSub(TugaParser.AddSubContext ctx);
	/**
	 * Exit a parse tree produced by the {@code AddSub}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitAddSub(TugaParser.AddSubContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Parens}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterParens(TugaParser.ParensContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Parens}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitParens(TugaParser.ParensContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Uminus}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterUminus(TugaParser.UminusContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Uminus}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitUminus(TugaParser.UminusContext ctx);
	/**
	 * Enter a parse tree produced by the {@code String}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterString(TugaParser.StringContext ctx);
	/**
	 * Exit a parse tree produced by the {@code String}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitString(TugaParser.StringContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Double}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterDouble(TugaParser.DoubleContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Double}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitDouble(TugaParser.DoubleContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Int}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterInt(TugaParser.IntContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Int}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitInt(TugaParser.IntContext ctx);
	/**
	 * Enter a parse tree produced by the {@code EqualDiff}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterEqualDiff(TugaParser.EqualDiffContext ctx);
	/**
	 * Exit a parse tree produced by the {@code EqualDiff}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitEqualDiff(TugaParser.EqualDiffContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Relacional}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterRelacional(TugaParser.RelacionalContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Relacional}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitRelacional(TugaParser.RelacionalContext ctx);
	/**
	 * Enter a parse tree produced by the {@code And}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterAnd(TugaParser.AndContext ctx);
	/**
	 * Exit a parse tree produced by the {@code And}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitAnd(TugaParser.AndContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Pow}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterPow(TugaParser.PowContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Pow}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitPow(TugaParser.PowContext ctx);
	/**
	 * Enter a parse tree produced by the {@code FuncCallExpr}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterFuncCallExpr(TugaParser.FuncCallExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code FuncCallExpr}
	 * labeled alternative in {@link TugaParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitFuncCallExpr(TugaParser.FuncCallExprContext ctx);
}