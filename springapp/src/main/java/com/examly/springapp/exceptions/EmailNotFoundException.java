package com.examly.springapp.exceptions;

public class EmailNotFoundException extends RuntimeException{
    public EmailNotFoundException(String msg){
        super(msg);
     }
}
