package com.pageflow.dsl.codegen;

import com.pageflow.dsl.ast.Ast;
import com.pageflow.dsl.semantic.AnalysisContext;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhpEmitterTest {
    @Test
    void usernameInputSetsRoleOnlyWhenItMatchesADeclaredRole() {
        PhpEmitter emitter = new PhpEmitter(new AnalysisContext());
        Ast.Route fallback = new Ast.Route(null, "SignIn", null, 1, 0);

        String withUsername = emitter.emit(new Ast.ControllerDecl("Login", List.of("username"), List.of(), fallback, 1, 0), List.of("student"));
        String withoutUsername = emitter.emit(new Ast.ControllerDecl("Other", List.of("email"), List.of(), fallback, 1, 0), List.of("student"));

        assertTrue(withUsername.contains("if (in_array($pf_username, ['student'], true)) $_SESSION['role'] = $pf_username;"));
        assertTrue(withUsername.contains("if (!in_array($pf_username, ['student'], true)) unset($_SESSION['role']);"));
        assertFalse(withoutUsername.contains("in_array("));
    }
}
