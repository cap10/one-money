package zw.co.jugaad.onemoneypayment.dto;


import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "transOrderNo",
        "orderNo",
        "orderAmt",
        "currency",
        "actAmt",
        "feeAmt",
        "taxAmt",
        "orderStatus"
})

public class InitiatePushResponse {

    @JsonProperty("transOrderNo")
    private String transOrderNo;
    @JsonProperty("orderNo")
    private String orderNo;
    @JsonProperty("orderAmt")
    private Integer orderAmt;
    @JsonProperty("currency")
    private String currency;
    @JsonProperty("actAmt")
    private Integer actAmt;
    @JsonProperty("feeAmt")
    private Integer feeAmt;
    @JsonProperty("taxAmt")
    private Integer taxAmt;
    @JsonProperty("orderStatus")
    private String orderStatus;
    @JsonIgnore
    private Map<String, Object> additionalProperties = new LinkedHashMap<String, Object>();

    @JsonProperty("transOrderNo")
    public String getTransOrderNo() {
        return transOrderNo;
    }

    @JsonProperty("transOrderNo")
    public void setTransOrderNo(String transOrderNo) {
        this.transOrderNo = transOrderNo;
    }

    @JsonProperty("orderNo")
    public String getOrderNo() {
        return orderNo;
    }

    @JsonProperty("orderNo")
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    @JsonProperty("orderAmt")
    public Integer getOrderAmt() {
        return orderAmt;
    }

    @JsonProperty("orderAmt")
    public void setOrderAmt(Integer orderAmt) {
        this.orderAmt = orderAmt;
    }

    @JsonProperty("currency")
    public String getCurrency() {
        return currency;
    }

    @JsonProperty("currency")
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    @JsonProperty("actAmt")
    public Integer getActAmt() {
        return actAmt;
    }

    @JsonProperty("actAmt")
    public void setActAmt(Integer actAmt) {
        this.actAmt = actAmt;
    }

    @JsonProperty("feeAmt")
    public Integer getFeeAmt() {
        return feeAmt;
    }

    @JsonProperty("feeAmt")
    public void setFeeAmt(Integer feeAmt) {
        this.feeAmt = feeAmt;
    }

    @JsonProperty("taxAmt")
    public Integer getTaxAmt() {
        return taxAmt;
    }

    @JsonProperty("taxAmt")
    public void setTaxAmt(Integer taxAmt) {
        this.taxAmt = taxAmt;
    }

    @JsonProperty("orderStatus")
    public String getOrderStatus() {
        return orderStatus;
    }

    @JsonProperty("orderStatus")
    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    @JsonAnyGetter
    public Map<String, Object> getAdditionalProperties() {
        return this.additionalProperties;
    }

    @JsonAnySetter
    public void setAdditionalProperty(String name, Object value) {
        this.additionalProperties.put(name, value);
    }

}
