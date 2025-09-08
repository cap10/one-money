package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;
import zw.co.jugaad.onemoneypayment.enums.Currency;


import java.math.BigDecimal;

@Data
public class OrderReq {
    private String transOrderNo;
    private BigDecimal orderAmt;
    private Currency currency;
    private int expireMinutes;
    private String remark;
    private String notifyUrl;
}
