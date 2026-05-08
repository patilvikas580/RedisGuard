package com.Vikas.Assesment.Exceptions;

public class TooManyRequestsException extends RuntimeException {

        public TooManyRequestsException(String message){
            super(message);
        }
    }