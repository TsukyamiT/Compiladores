grammar Calc;

prog   : stat+ EOF;

stat   : 'print' expr NEWLINE;

expr   : '-' expr                          # Uminus
       | '(' expr ')'                      # Parens
       | <assoc=right> expr '^'  expr      # Pow
       | expr op=('*'|'/') expr            # MulDiv
       | expr op=('+'|'-') expr            # AddSub
       | INT                               # Int
       ;

INT      : DIGIT+ ;
NEWLINE  : '\r'? '\n' ;
WS       : [ \t\r\n]+ -> skip ;

fragment
DIGIT    : [0-9] ; 
