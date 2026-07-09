// Generated from C:/Users/tteod/OneDrive/Ambiente de Trabalho/uni/Programacao/compiladores/P4/T08-code/LExpr.g4 by ANTLR 4.13.2
package LExpr;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link LExprParser}.
 */
public interface LExprListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link LExprParser#s}.
	 * @param ctx the parse tree
	 */
	void enterS(LExprParser.SContext ctx);
	/**
	 * Exit a parse tree produced by {@link LExprParser#s}.
	 * @param ctx the parse tree
	 */
	void exitS(LExprParser.SContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Add_MINUS}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void enterAdd_MINUS(LExprParser.Add_MINUSContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Add_MINUS}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void exitAdd_MINUS(LExprParser.Add_MINUSContext ctx);
	/**
	 * Enter a parse tree produced by the {@code NEGATIVE}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void enterNEGATIVE(LExprParser.NEGATIVEContext ctx);
	/**
	 * Exit a parse tree produced by the {@code NEGATIVE}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void exitNEGATIVE(LExprParser.NEGATIVEContext ctx);
	/**
	 * Enter a parse tree produced by the {@code POW}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void enterPOW(LExprParser.POWContext ctx);
	/**
	 * Exit a parse tree produced by the {@code POW}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void exitPOW(LExprParser.POWContext ctx);
	/**
	 * Enter a parse tree produced by the {@code LPAREN_RPAREN}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void enterLPAREN_RPAREN(LExprParser.LPAREN_RPARENContext ctx);
	/**
	 * Exit a parse tree produced by the {@code LPAREN_RPAREN}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void exitLPAREN_RPAREN(LExprParser.LPAREN_RPARENContext ctx);
	/**
	 * Enter a parse tree produced by the {@code DOUBLE}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void enterDOUBLE(LExprParser.DOUBLEContext ctx);
	/**
	 * Exit a parse tree produced by the {@code DOUBLE}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void exitDOUBLE(LExprParser.DOUBLEContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Mult_DIV}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void enterMult_DIV(LExprParser.Mult_DIVContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Mult_DIV}
	 * labeled alternative in {@link LExprParser#e}.
	 * @param ctx the parse tree
	 */
	void exitMult_DIV(LExprParser.Mult_DIVContext ctx);
}