package zw.co.jugaad.onemoneypayment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class OneMoneyTransactionRequestDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 4163863948739424914L;

    @JsonProperty("transOrderNo")
    private String transactionOrderNumber;

    @JsonProperty("amt")
    private BigDecimal amount;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("mobileNo")
    private String mobileNumber;

    @JsonProperty("goodsName")
    private String goodsName;

    @JsonProperty("notifyUrl")
    private String notifyUrl;

    @Override
    public String toString() {
        return "OneMoneyTransactionRequestDto{" +
                "transactionOrderNumber='" + transactionOrderNumber + '\'' +
                ", amount=" + (amount != null ? amount.toPlainString() : "null") +
                ", currency='" + currency + '\'' +
                ", mobileNumber='" + mobileNumber + '\'' +
                ", goodsName='" + goodsName + '\'' +
                ", notifyUrl='" + notifyUrl + '\'' +
                '}';
    }
}