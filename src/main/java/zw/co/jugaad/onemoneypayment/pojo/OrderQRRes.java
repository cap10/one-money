package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;

@Data
public class OrderQRRes {
    private String qrCode;
    private String transOrderNo;
}
