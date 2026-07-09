grammar Grammer;

prog   : expr EOF;

expr   : s
       ;

s : '('l')' | 'a';
l : l','s | s;

WS       : [ \r\t\n]+ -> skip ;


