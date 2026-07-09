grammar Tuga;

prog   : stat+ EOF;

stat   : 'escreve' expr ';'                     # Escreve
       | varlist ':' tipo ';'                   # Declaracao
       | VARIABLE '<-' expr ';'                 # Afectacao
       | 'inicio' stat* 'fim'                   # Bloco
       | 'enquanto' '(' expr ')' stat           # Enquanto
       | 'se' '(' expr ')' stat ('senao' stat)? # SeSenao
       | ';'                                    # Vazia
       ;

varlist: VARIABLE (',' VARIABLE)* ;

tipo   : 'inteiro'
       | 'real'
       | 'string'
       | 'booleano'
       ;

expr   : '(' expr ')'                      # Parens
       | op=('-'|NOT) expr                 # Uminus
       | <assoc=right> expr '^'  expr      # Pow
       | expr op=('*'|'/'|'%') expr        # MulDiv
       | expr op=('+'|'-') expr            # AddSub
       | expr op=('<'|'>'|'<='|'>=') expr  # Relacional
       | expr op=(EQUAL|DIFF) expr         # EqualDiff
       | expr 'e' expr                     # And
       | expr 'ou' expr                    # Or
       | op=(TRUE|FALSE)                   # TrueFalse
       | STRING                            # String
       | INT                               # Int
       | DOUBLE                            # Double
       | VARIABLE                          # Variable
       ;

TRUE     : 'verdadeiro';
FALSE    : 'falso';
NOT      : 'nao';
EQUAL    : 'igual';
DIFF     : 'diferente';
STRING   : '"' (~["\\] | '\\' .)* '"' ;
INT      : DIGIT+ ;
DOUBLE   : DIGIT+ ('.' DIGIT+)?;
VARIABLE : (LETTER | '_') (LETTER | DIGIT | '_')* ;


SL_COMMENT : '//' .*? (EOF|'\n') -> skip; // single-line comment
ML_COMMENT : '/*' .*? '*/' -> skip ; // multi-line comment
WS       : [ \r\t\n]+ -> skip ;

fragment
DIGIT    : [0-9] ;

fragment
LETTER   : [a-zA-Z];
