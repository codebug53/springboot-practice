package com.practice.banking.exception;

import java.math.BigDecimal;

public class TransferNegativeFundsException  extends  RuntimeException{

       public TransferNegativeFundsException(BigDecimal amount){
           super("negative funds can't be transferred "+amount);
       }
}
