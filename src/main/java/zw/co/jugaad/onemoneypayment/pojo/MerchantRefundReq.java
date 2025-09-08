package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MerchantRefundReq {
    private String transOrderNo;
    private String originalTransOrderNo;
    private BigDecimal refundAmt;
    private String remark;
    private String notifyUrl;
}
