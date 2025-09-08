package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;
import zw.co.jugaad.onemoneypayment.enums.Currency;

@Data
public class B2CReq {
    private String transOrderNo;
    private String orderAmt;
    private Currency currency;
    private String remark;
    private String notifyUrl;
    private String resCstMobile;
    private String resCstIdNumber;
    private String payBankNo;
    private String payBankVoucherNo;
    private String businessType;
}
