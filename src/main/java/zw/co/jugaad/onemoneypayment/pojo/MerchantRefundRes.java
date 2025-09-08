package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MerchantRefundRes {
    private String refundOrderNo;
    private String transOrderNo;
    private BigDecimal refundAmt;
    private String remark;
}
