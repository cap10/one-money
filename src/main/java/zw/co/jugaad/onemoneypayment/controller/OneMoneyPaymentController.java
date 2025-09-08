package zw.co.jugaad.onemoneypayment.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import zw.co.jugaad.onemoneypayment.dto.OneMoneyTransactionRequest;
import zw.co.jugaad.onemoneypayment.service.OneMoneyPayment;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/onemoney")
public class OneMoneyPaymentController {

    private final OneMoneyPayment paymentService;

    private final ObjectMapper objectMapper;

    @Autowired
    public OneMoneyPaymentController(OneMoneyPayment paymentService, ObjectMapper objectMapper) {
        this.paymentService = paymentService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/payment")
    public ResponseEntity<?> encryptPaymentRequest(@RequestBody OneMoneyTransactionRequest paymentRequest) {
        try {


            var response = paymentService.pay(paymentRequest.getTransactionOrderNumber(), paymentRequest.getMobileNumber(), paymentRequest.getAmount(), paymentRequest.getCurrency(), paymentRequest.getGoodsName(), "Yala",
                    paymentRequest.getNotifyUrl());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Transaction failed");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/check-status")
    public ResponseEntity<?> checkStatus(@RequestParam String  transOrderNo) {
        try {


            var response = paymentService.checkStatus(transOrderNo);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to encrypt payment request");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }


    @PostMapping("/webhook")
    public ResponseEntity<?> encryptPaymentRequest(@RequestBody String paymentRequest) throws JsonProcessingException {
       log.info("Payment request: {}", objectMapper.writeValueAsString(paymentRequest));

       return ResponseEntity.ok("Ok");
    }


}