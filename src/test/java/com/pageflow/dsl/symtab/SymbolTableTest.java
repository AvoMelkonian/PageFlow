package com.pageflow.dsl.symtab;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SymbolTableTest{
 @Test void globalVisibleInsideController(){SymbolTable t=new SymbolTable();t.define(Symbol.simple("g",Symbol.Kind.VARIABLE,"int",1));t.enterScope(ScopeKind.CONTROLLER);assertTrue(t.resolve("g").isPresent());}
 @Test void localNotVisibleAfterFunctionEnds(){SymbolTable t=new SymbolTable();t.enterScope(ScopeKind.FUNCTION);t.define(Symbol.simple("x",Symbol.Kind.VARIABLE,"int",2));t.exitScope();assertTrue(t.resolve("x").isEmpty());}
 @Test void duplicateSameScopeRejected(){SymbolTable t=new SymbolTable();t.define(Symbol.simple("x",Symbol.Kind.VARIABLE,"int",1));assertThrows(IllegalArgumentException.class,()->t.define(Symbol.simple("x",Symbol.Kind.VARIABLE,"int",2)));}
 @Test void enclosingNameShadowRejected(){SymbolTable t=new SymbolTable();t.define(Symbol.simple("x",Symbol.Kind.VARIABLE,"int",1));t.enterScope(ScopeKind.FUNCTION);assertThrows(IllegalArgumentException.class,()->t.define(Symbol.simple("x",Symbol.Kind.PARAMETER,"int",2)));}
 @Test void undefinedNameIsEmpty(){assertTrue(new SymbolTable().resolve("missing").isEmpty());}
 @Test void cannotExitGlobal(){assertThrows(IllegalStateException.class,()->new SymbolTable().exitScope());}
 @Test void parametersOnlyVisibleInFunction(){SymbolTable t=new SymbolTable();t.enterScope(ScopeKind.FUNCTION);t.define(Symbol.simple("p",Symbol.Kind.PARAMETER,"int",2));assertTrue(t.resolve("p").isPresent());t.exitScope();assertTrue(t.resolve("p").isEmpty());}
}
