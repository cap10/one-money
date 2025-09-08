package zw.co.jugaad.onemoneypayment.dto;


import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "status",
        "messageVariable",
        "message",
        "code",
        "timestamp",
        "data",
        "success",
        "encryptKey",
        "signData"
})

public class CBSPushResponse {

    @JsonProperty("status")
    private String status;
    @JsonProperty("messageVariable")
    private List<Object> messageVariable;
    @JsonProperty("message")
    private String message;
    @JsonProperty("code")
    private Integer code;
    @JsonProperty("timestamp")
    private Long timestamp;
    @JsonProperty("data")
    private String data;
    @JsonProperty("success")
    private Boolean success;
    @JsonProperty("encryptKey")
    private String encryptKey;
    @JsonProperty("signData")
    private String signData;
    @JsonIgnore
    private Map<String, Object> additionalProperties = new LinkedHashMap<String, Object>();

    @JsonProperty("status")
    public String getStatus() {
        return status;
    }

    @JsonProperty("status")
    public void setStatus(String status) {
        this.status = status;
    }

    @JsonProperty("messageVariable")
    public List<Object> getMessageVariable() {
        return messageVariable;
    }

    @JsonProperty("messageVariable")
    public void setMessageVariable(List<Object> messageVariable) {
        this.messageVariable = messageVariable;
    }

    @JsonProperty("message")
    public String getMessage() {
        return message;
    }

    @JsonProperty("message")
    public void setMessage(String message) {
        this.message = message;
    }

    @JsonProperty("code")
    public Integer getCode() {
        return code;
    }

    @JsonProperty("code")
    public void setCode(Integer code) {
        this.code = code;
    }

    @JsonProperty("timestamp")
    public Long getTimestamp() {
        return timestamp;
    }

    @JsonProperty("timestamp")
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    @JsonProperty("data")
    public String getData() {
        return data;
    }

    @JsonProperty("data")
    public void setData(String data) {
        this.data = data;
    }

    @JsonProperty("success")
    public Boolean getSuccess() {
        return success;
    }

    @JsonProperty("success")
    public void setSuccess(Boolean success) {
        this.success = success;
    }

    @JsonProperty("encryptKey")
    public String getEncryptKey() {
        return encryptKey;
    }

    @JsonProperty("encryptKey")
    public void setEncryptKey(String encryptKey) {
        this.encryptKey = encryptKey;
    }

    @JsonProperty("signData")
    public String getSignData() {
        return signData;
    }

    @JsonProperty("signData")
    public void setSignData(String signData) {
        this.signData = signData;
    }

    @JsonAnyGetter
    public Map<String, Object> getAdditionalProperties() {
        return this.additionalProperties;
    }

    @JsonAnySetter
    public void setAdditionalProperty(String name, Object value) {
        this.additionalProperties.put(name, value);
    }

    public CBSPushResponse() {
    }

    public CBSPushResponse(String status, List<Object> messageVariable, String message, Integer code, Long timestamp, String data, Boolean success, String encryptKey, String signData) {
        this.status = status;
        this.messageVariable = messageVariable;
        this.message = message;
        this.code = code;
        this.timestamp = timestamp;
        this.data = data;
        this.success = success;
        this.encryptKey = encryptKey;
        this.signData = signData;
    }
}
