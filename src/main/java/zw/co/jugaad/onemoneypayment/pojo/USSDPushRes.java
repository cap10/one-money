package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;
import zw.co.jugaad.onemoneypayment.enums.Currency;


import java.math.BigDecimal;

@Data
public class USSDPushRes {
    private String transOrderNo;
    private String orderNo;
    private BigDecimal orderAmt;
    private Currency currency;
    private BigDecimal actAmt;
    private BigDecimal feeAmt;
    private BigDecimal taxAmt;
    private String orderStatus;
}
