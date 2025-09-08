package zw.co.jugaad.onemoneypayment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class C2BPushRequestDto implements Serializable {

    @Serial
    private static final long serialVersionUID = -493470976172465686L;

    @JsonProperty("timestamp")
    private String timestamp;

    @JsonProperty("random")
    private String random;

    @JsonProperty("language")
    private String language;

    @JsonProperty("encryptKeyId")
    private String encryptKeyId;

    @JsonProperty("merNo")
    private String merNo;

    @JsonProperty("encryptData")
    private String encryptData;

    @JsonProperty("encryptKey")
    private String encryptKey;

    @JsonProperty("signData")
    private String signData;


}