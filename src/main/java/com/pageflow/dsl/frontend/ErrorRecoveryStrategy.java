package com.pageflow.dsl.frontend;

import org.antlr.v4.runtime.DefaultErrorStrategy;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.RecognitionException;

public class ErrorRecoveryStrategy extends DefaultErrorStrategy {
    /** Uses ANTLR's single-token insertion/deletion and resynchronization to continue after errors. */
    @Override
    public void recover(Parser recognizer, RecognitionException exception) {
        super.recover(recognizer, exception);
    }
}
