package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;
import zw.co.jugaad.onemoneypayment.enums.Currency;


import java.math.BigDecimal;

@Data
public class USSDPushReq {
    private String transOrderNo;
    private BigDecimal amt;
    private Currency currency;
    private String mobileNo;
    private String goodsName;
    private String notifyUrl;
}
