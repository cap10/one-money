package zw.co.jugaad.onemoneypayment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import zw.co.jugaad.onemoneypayment.dto.C2BPushRequestDto;

@FeignClient(name = "onemoney", url = "http://172.28.255.24:8087")
public interface OneMoneyFeignClient {

    @PostMapping(value = "/api/pay/payment/push", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    String initiateC2BPayment(@RequestBody final C2BPushRequestDto request);

    @PostMapping(value = "/api/pay/payment/order/status/query", consumes = MediaType.APPLICATION_JSON_VALUE)
    String queryTransactionStatus(@RequestBody final C2BPushRequestDto request);
}