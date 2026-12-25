package com.pageflow.dsl.symtab;

import java.util.List;

public record Symbol(String name, Kind kind, String declaredType, int declarationLine,
                     List<String> parameterTypes, String returnType) {
    public enum Kind {VARIABLE, FUNCTION, PAGE, CONTROLLER, ROLE, PARAMETER}

    public Symbol {
        parameterTypes = parameterTypes == null ? List.of() : List.copyOf(parameterTypes);
    }

    public static Symbol simple(String name, Kind kind, String type, int line) {
        return new Symbol(name, kind, type, line, List.of(), null);
    }
}
