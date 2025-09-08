package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;

@Data
public class BaseResDTO {
    private String data;
    private String encryptKey;
    private String message;
    private boolean success;
    private String status;
}
