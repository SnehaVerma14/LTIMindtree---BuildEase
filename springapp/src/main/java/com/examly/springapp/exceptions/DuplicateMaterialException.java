package com.examly.springapp.exceptions;

public class DuplicateMaterialException extends RuntimeException{
     public DuplicateMaterialException(String msg){
        super(msg);
     }
}
