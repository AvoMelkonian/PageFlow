package com.pageflow.dsl.codegen;

/** Emits calls to the shared session role guard. */
public final class SessionGuardEmitter {
    /** Creates a guard emitter. */
    public SessionGuardEmitter() { }

    /** Emits a PHP page-entry guard for the declared role. */
    public String emit(String requiredRole, String signInUrl) {
        return "pageflow_runtime_require_role(" + phpString(requiredRole) + ", " + phpString(signInUrl) + ");\n";
    }

    private String phpString(String value) {
        return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }
}
