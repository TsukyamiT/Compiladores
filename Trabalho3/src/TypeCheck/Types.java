package TypeCheck;

public enum Types {
    INTEIRO,
    REAL,
    BOLEANO,
    PALAVRAS,
    VAZIO,
    ERRO;

    public static Types convert(byte value){
        return Types.values()[value];
    }

    public static boolean isAssignable(Types varType, Types exprType) {
        if(varType == INTEIRO && exprType == INTEIRO)
            return true;
        else if (varType == REAL && exprType.isNumber())
            return true;
        else if (varType == PALAVRAS && exprType == PALAVRAS)
            return true;
        else if (varType == BOLEANO && exprType == BOLEANO)
            return true;

        return false;
    }

    public static Types getTypeFromString(String text) {
        if(text.equals("inteiro"))
            return INTEIRO;
        else if (text.equals("real"))
            return REAL;
        else if (text.equals("string"))
            return PALAVRAS;
        else if (text.equals("booleano"))
            return BOLEANO;
        else if (text.equals("vazio"))
            return VAZIO;

        return ERRO;
    }

    public boolean isNumber(){
        return this == Types.INTEIRO || this == Types.REAL;
    }

    @Override
    public String toString() {
        if(this.equals(INTEIRO))
            return "inteiro";
        else if (this.equals(REAL))
            return "real";
        else if (this.equals(PALAVRAS))
            return "string";
        else if (this.equals(BOLEANO))
            return "booleano";
        else if (this.equals(VAZIO))
            return "vazio";
        else
            return "erro";
    }
}
