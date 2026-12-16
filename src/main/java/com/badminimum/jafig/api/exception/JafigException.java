package com.badminimum.jafig.api.exception;

@SuppressWarnings({ "NonExceptionNameEndsWithException" , "ExceptionClassNameDoesntEndWithException" })
public sealed interface JafigException
        permits JafigException.Checked, JafigException.Unchecked {
    non-sealed class Unchecked
            extends RuntimeException
            implements JafigException {
        protected Unchecked( String message , Object... args ) {
            super( String.format( message , args ) );
        }

        public Unchecked() {
            super();
        }

        public Unchecked( String message ) {
            super( message );
        }

        public Unchecked( String message , Throwable cause ) {
            super( message , cause );
        }

        public Unchecked( Throwable cause ) {
            super( cause );
        }

        protected Unchecked(
                String message , Throwable cause , boolean enableSuppression , boolean writableStackTrace ) {
            super( message , cause , enableSuppression , writableStackTrace );
        }
    }

    non-sealed class Checked
            extends Exception
            implements JafigException {
        protected Checked( String message , Object... args ) {
            super( String.format( message , args ) );
        }

        public Checked() {
            super();
        }

        public Checked( String message ) {
            super( message );
        }

        public Checked( String message , Throwable cause ) {
            super( message , cause );
        }

        public Checked( Throwable cause ) {
            super( cause );
        }

        protected Checked( String message , Throwable cause , boolean enableSuppression , boolean writableStackTrace ) {
            super( message , cause , enableSuppression , writableStackTrace );
        }
    }
}