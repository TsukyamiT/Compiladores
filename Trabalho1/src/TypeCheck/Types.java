package TypeCheck;

public enum Types {
    INTEIRO,
    REAL,
    BOLEANO,
    PALAVRAS,
    ERRO;

    public static Types convert(byte value){
        return Types.values()[value];
    }

    public boolean isNumber(){
        return this == Types.INTEIRO || this == Types.REAL;
    }
}
