package zw.co.jugaad.onemoneypayment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class OneMoneyTransactionStatusRequestDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 4163863948739424914L;

    @JsonProperty("transOrderNo")
    private String transactionOrderNumber;

}