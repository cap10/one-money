package zw.co.jugaad.onemoneypayment.service;

import cn.hutool.core.util.RandomUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import zw.co.jugaad.onemoneypayment.client.OneMoneyFeignClient;
import zw.co.jugaad.onemoneypayment.dto.C2BPushRequestDto;
import zw.co.jugaad.onemoneypayment.dto.C2BPushResponseDto;
import zw.co.jugaad.onemoneypayment.util.OneMoneyCrypto;
import zw.co.jugaad.onemoneypayment.dto.OneMoneyTransactionRequestDto;


import java.math.BigDecimal;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static zw.co.jugaad.onemoneypayment.util.UniqueRandomNumberGenerator.generateUnique13DigitNumber;

@Service
@RequiredArgsConstructor
@Log4j2
public class OneMoneyPayment {

    private final OneMoneyFeignClient oneMoneyFeignClient;

    private final ObjectMapper objectMapper;

    private final Environment environment;

    public C2BPushResponseDto pay(final String mobile,
                                  final BigDecimal amount,
                                  final String currencyCode,
                                  final String reference,
                                  final String merchantName) throws Exception {
        log.debug("Payment Request: mobile :  {}: amount: {} : currency : {} : reference: {} : merchantName: {}", mobile, amount, currencyCode, reference, merchantName);

        final OneMoneyTransactionRequestDto oneMoneyTransactionRequestDto = new OneMoneyTransactionRequestDto();
        oneMoneyTransactionRequestDto.setAmount(amount);
        oneMoneyTransactionRequestDto.setCurrency(currencyCode);
        oneMoneyTransactionRequestDto.setGoodsName(reference);
        oneMoneyTransactionRequestDto.setMobileNumber(mobile);
        oneMoneyTransactionRequestDto.setNotifyUrl("http://myurl");
        oneMoneyTransactionRequestDto.setTransactionOrderNumber(generateUnique13DigitNumber());

        log.info("pay oneMoneyTransactionRequestDto:{}", objectMapper.writeValueAsString(oneMoneyTransactionRequestDto));

        final String randomAesKey = RandomUtil.randomString(16);

        log.info("randomAesKey:{}", randomAesKey);


        final String publicKeyStr = environment.getProperty("onemoney.public-key");
        log.debug("Public Key: {}", publicKeyStr);

        final String privateKeyStr = environment.getProperty("onemoney.private-key");
        log.debug("Private Key: {}", privateKeyStr);

        OneMoneyCrypto oneMoneyCrypto = new OneMoneyCrypto(publicKeyStr.replaceAll("\\s+", "").trim(), privateKeyStr.replaceAll("\\s+", "").trim());

        String encryptData = oneMoneyCrypto.encryptPayload(objectMapper.writeValueAsString(oneMoneyTransactionRequestDto), randomAesKey);
        String encryptKey = oneMoneyCrypto.encryptSecretKey(randomAesKey);
        String signedData = OneMoneyCrypto.signWithSha256(objectMapper.writeValueAsString(oneMoneyTransactionRequestDto));

        // Create an instance of C2BPushRequestDto using the builder pattern
        final C2BPushRequestDto c2bPushRequestDto = C2BPushRequestDto.builder()
                .timestamp(System.currentTimeMillis())
                .random(RandomStringUtils.randomAlphanumeric(16).toUpperCase(Locale.ENGLISH))
                .encryptKeyId("Yal@123")
                .merNo("1887984494234583044")
                .encryptData(encryptData)
                .encryptKey(encryptKey)
                .signData(signedData)
                .build();

        log.debug("pay c2bPushRequestDto:{}", objectMapper.writeValueAsString(c2bPushRequestDto));

        return oneMoneyFeignClient.initiateC2BPayment(c2bPushRequestDto);
    }
}
