grammar LExpr;

s : e ;

e : MINUS e             # NEGATIVE
  | LPAREN e RPAREN     # LPAREN_RPAREN
  | <assoc=right> e POW e             # POW
  | e op=(MULT|DIV) e 		# Mult_DIV
  | e op=(ADD|MINUS) e 		# Add_MINUS
  | DOUBLE        		# DOUBLE
  ;

MULT: '*' ;
ADD : '+' ;
MINUS: '-';
DIV : '/';
LPAREN: '(';
RPAREN: ')';
POW: '^';
INT : [0-9]+ ;
DOUBLE : DIGIT+ | DIGIT* ('.' DIGIT | DIGIT '.')DIGIT*;
WS : [ \t\r\n]+ -> skip ;

fragment
DIGIT: [0-9];
