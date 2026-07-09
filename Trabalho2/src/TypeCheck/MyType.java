package TypeCheck;

public class MyType {
    private Object value;

    public MyType(int value) {
        this.value = value;
    }

    public MyType(double value) {
        this.value = value;
    }

    public MyType(boolean value) {
        this.value = value;
    }

    public MyType(String value) {
        this.value = value;
    }

    public Object getValue() {
        return value;
    }

    public boolean isInt() {
        return value instanceof Integer;
    }

    public boolean isDouble() {
        return value instanceof Double;
    }

    public boolean isBoolean() {
        return value instanceof Boolean;
    }

    public boolean isString() {
        return value instanceof String;
    }

    public Integer asInt() {
        return (Integer) value;
    }

    public Double asDouble() {
        return (Double) value;
    }

    public Boolean asBoolean() {
        return (Boolean) value;
    }

    public String asString() {
        return (String) value;
    }
}
