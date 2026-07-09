grammar PL2EX3;

prog   : expr EOF;

expr   : expr (PLUS|MINUS) expr
       | expr (DIV|TIMES) expr
       | NUMBER
       | ID
       | LPAREN expr RPAREN
       ;

PLUS     : '+' ;
MINUS    : '-' ;
TIMES    : '*' ;
DIV      : '/' ;
LPAREN   : '(' ;
RPAREN   : ')' ;
ID       : ('_' | LETTER) (LETTER | DIGIT | '_')* ;
NUMBER   : DIGIT+ | DIGIT* ('.' DIGIT | DIGIT '.') DIGIT* ;
WS       : [ \r\t\n]+ -> skip ;

fragment
DIGIT    : [0-9] ;

fragment
LETTER   : [a-zA-Z] ;