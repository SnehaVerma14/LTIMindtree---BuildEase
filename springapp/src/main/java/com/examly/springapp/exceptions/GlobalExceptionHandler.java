package com.examly.springapp.exceptions;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.examly.springapp.model.ErrorLog;
import com.examly.springapp.repository.ErrorLogRepo;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ErrorLogRepo errorLogRepo;

    public GlobalExceptionHandler(ErrorLogRepo errorLogRepo){
        this.errorLogRepo = errorLogRepo;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handlingException(MethodArgumentNotValidException e)
    {
        Map<String,String> errors=new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error->
        {
            errors.put(error.getField(),error.getDefaultMessage());
        });
        return new ResponseEntity<>(errors, HttpStatusCode.valueOf(400));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleUnreadException(HttpMessageNotReadableException e)
    {
        Map<String,String> errors=new HashMap<>();
        errors.put("error", "Invalid request format");
        errors.put("details",e.getMostSpecificCause().getMessage());
        return new ResponseEntity<>(errors,HttpStatusCode.valueOf(400));
    }

    @ExceptionHandler(EmailNotFoundException.class)
    public ResponseEntity<String> handleEmailNotFoundException(EmailNotFoundException e){
            errorLogRepo.save(new ErrorLog("ERROR",
            "DATABASE",
            500,
            "Email not found",
            new Date(),
            "ANY",
            "UserService"));
        return new ResponseEntity<>(e.getMessage(),HttpStatusCode.valueOf(500));
    }

    @ExceptionHandler(DuplicateMaterialException.class)
    public ResponseEntity<String> handleDuplicateMaterialException(DuplicateMaterialException e){
        errorLogRepo.save(new ErrorLog("ERROR",
            "DATABASE",
            500,
            "Duplicate material name found",
            new Date(),
            "ANY",
            "MaterialService"));
        return new ResponseEntity<>(e.getMessage(),HttpStatusCode.valueOf(500));
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<String> handleDuplicateUsernameException(DuplicateEmailException e){
        errorLogRepo.save(new ErrorLog("ERROR",
            "DATABASE",
            500,
            "Duplicate username found",
            new Date(),
            "ANY",
            "UserService"));
        return new ResponseEntity<>(e.getMessage(),HttpStatusCode.valueOf(500));
    }

    @ExceptionHandler(MaterialDeletionException.class)
    public ResponseEntity<String> handleMaterialDeletionException(MaterialDeletionException e){
        errorLogRepo.save(new ErrorLog("ERROR",
            "DATABASE",
            500,
            "Material has a foreign key",
            new Date(),
            "ANY",
            "MaterialService"));
        return new ResponseEntity<>(e.getMessage(),HttpStatusCode.valueOf(500));
    }
    @ExceptionHandler(MaterialRequestException.class)
    public ResponseEntity<String> handleMaterialRequestException(MaterialRequestException e){
        errorLogRepo.save(new ErrorLog("ERROR",
            "DATABASE",
            500,
            "Material Request error",
            new Date(),
            "ANY",
            "MaterialRequestService"));
        return new ResponseEntity<>(e.getMessage(),HttpStatusCode.valueOf(500));
    }

  

    @ExceptionHandler(OtpException.class)
    public ResponseEntity<String> handleOtpException(OtpException e){
        errorLogRepo.save(new ErrorLog("ERROR",
            "SERVICE",
            500,
            "Otp is incorrect",
            new Date(),
            "ANY",
            "UserService"));
        return new ResponseEntity<>(e.getMessage(),HttpStatusCode.valueOf(500));
    }
}
