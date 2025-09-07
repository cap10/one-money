package zw.co.jugaad.onemoneypayment.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import zw.co.jugaad.onemoneypayment.dto.OneMoneyTransactionRequestDto;
import zw.co.jugaad.onemoneypayment.service.OneMoneyPayment;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/onemoney")
public class OneMoneyPaymentController {

    private final OneMoneyPayment paymentService;

    @Autowired
    public OneMoneyPaymentController( OneMoneyPayment paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/payment")
    public ResponseEntity<?> encryptPaymentRequest(@RequestBody OneMoneyTransactionRequestDto paymentRequest) {
        try {


            var response = paymentService.pay(paymentRequest.getMobileNumber(), paymentRequest.getAmount(), paymentRequest.getCurrency(), paymentRequest.getGoodsName(), "Yala");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to encrypt payment request");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }


}