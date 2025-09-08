package zw.co.jugaad.onemoneypayment.pojo;


import lombok.Data;

import java.time.Instant;

@Data
public class BaseReqDTO {
    private String timestamp = Instant.now().getEpochSecond() + "000";
    private String random = Instant.now().getEpochSecond() + "000";
    private String language = "en";
    private String merNo="1887984494234583044";
    private String encryptData;
    private String encryptKey;
    private String signData;
}
