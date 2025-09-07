package zw.co.jugaad.onemoneypayment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class C2BPushResponseDto implements Serializable {

    @Serial
    private static final long serialVersionUID = -3838537321116195243L;

    @JsonProperty("status")
    private String status;

    @JsonProperty("messageVariable")
    private String messageVariable;

    @JsonProperty("message")
    private String message;

    @JsonProperty("code")
    private int code;

    @JsonProperty("timestamp")
    private long timestamp;

    @JsonProperty("success")
    private boolean success;

    @JsonProperty("data")
    private String data;

    @JsonProperty("encryptKey")
    private String encryptKey;

    @JsonProperty("signData")
    private String signData;
}