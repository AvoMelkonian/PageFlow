package com.pageflow.dsl.symtab;
import java.util.List;
public record Symbol(String name,Kind kind,String declaredType,int declarationLine,List<String> parameterTypes,String returnType){public enum Kind{VARIABLE,FUNCTION,PAGE,CONTROLLER,ROLE,PARAMETER}public Symbol{parameterTypes=parameterTypes==null?List.of():List.copyOf(parameterTypes);}public static Symbol simple(String n,Kind k,String t,int l){return new Symbol(n,k,t,l,List.of(),null);}}
