package CodeGenerator;

import TypeCheck.Types;

import java.util.List;

public class FunctionInfo {
    String name;              // nome da função
    Types returnType;         // tipo de retorno
    List<Types> paramTypes;   // tipos dos parâmetros (em ordem)
    int address;              // posição da primeira instrução da função
    boolean isVoid;           // true se a função não retorna valor

    public FunctionInfo(String name, Types returnType, List<Types> paramTypes, int address, boolean isVoid) {
        this.name = name;
        this.returnType = returnType;
        this.paramTypes = paramTypes;
        this.address = address;
        this.isVoid = isVoid;
    }

    public int getParamCount() {
        return paramTypes.size();
    }
}
