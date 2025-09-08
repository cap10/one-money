package zw.co.jugaad.onemoneypayment.service;

import cn.hutool.core.util.RandomUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import zw.co.jugaad.onemoneypayment.dto.CBSPushResponse;
import zw.co.jugaad.onemoneypayment.dto.InitiatePushResponse;
import zw.co.jugaad.onemoneypayment.dto.OneMoneyTransactionStatusRequestDto;
import zw.co.jugaad.onemoneypayment.util.Cryptography;
import zw.co.jugaad.onemoneypayment.client.OneMoneyFeignClient;
import zw.co.jugaad.onemoneypayment.dto.C2BPushRequestDto;
import zw.co.jugaad.onemoneypayment.dto.C2BPushResponseDto;
import zw.co.jugaad.onemoneypayment.util.OneMoneyCrypto;
import zw.co.jugaad.onemoneypayment.dto.OneMoneyTransactionRequestDto;


import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.time.Instant;


import static zw.co.jugaad.onemoneypayment.util.UniqueRandomNumberGenerator.generateUnique13DigitNumber;

@Service
@RequiredArgsConstructor
@Log4j2
public class OneMoneyPayment {

    private final OneMoneyFeignClient oneMoneyFeignClient;

    private final ObjectMapper objectMapper;

    private final Environment environment;

    public InitiatePushResponse pay(final String transOrderNumber,
            final String mobile,
                               final BigDecimal amount,
                               final String currencyCode,
                               final String reference,
                               final String merchantName, String notifyUrl) throws Exception {
        log.debug("Payment Request: mobile :  {}: amount: {} : currency : {} : reference: {} : merchantName: {}", mobile, amount, currencyCode, reference, merchantName);

        final OneMoneyTransactionRequestDto oneMoneyTransactionRequestDto = new OneMoneyTransactionRequestDto();
        oneMoneyTransactionRequestDto.setAmount(String.format("%.2f", amount));
        oneMoneyTransactionRequestDto.setCurrency(currencyCode);
        oneMoneyTransactionRequestDto.setGoodsName(reference);
        oneMoneyTransactionRequestDto.setMobileNumber(mobile);
        oneMoneyTransactionRequestDto.setNotifyUrl(notifyUrl);
        oneMoneyTransactionRequestDto.setTransactionOrderNumber(transOrderNumber);

        log.info("pay oneMoneyTransactionRequestDto:{}", objectMapper.writeValueAsString(oneMoneyTransactionRequestDto));

        final String randomAesKey = RandomUtil.randomString(16);

        log.info("randomAesKey:{}", randomAesKey);


        Cryptography cry = new Cryptography(
                "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAzT00cO3c0GKpFSRA2JTfYKiPfwthrG3Q1PRaOEm1rdBkGWEL3120Ukh/OBRPpzSJHgffyivWtdxUIREEFehdARG3Ru/nhehmPbzODLInVUXib6VTmyc+o9NssQwzuqyXtHCpFOAcZUyIliI12MREz3pWRFdU9vutPE7egBdiInzRdm5hC1z809Q/OA4HkosQqpvHF24Tmjfvj97gUY/zwrX0dY5PRsIlJjuV1K5zhXu3TDYbbC8Nyclmbsk1AYGS9kQKtJsYWaN4zIM8svz5IGT8Mg/FTARGKyhSXDR0lJ3ZvLYdvrVNu1XD5/OR6m+9Z1BbWeYPwXK5tGe9LEH2nQIDAQAB",
                "MIIEoQIBAAKCAQBPn1zw6flsKBnUMXv3BV5fRYDw8y6frRWxT9c+a1nZNrromfKkft37YK0m4mab21PL8Mch/YrrwsJwl4Mm4X6ei1OEQeuCDq4rOAg5mOTdqj5ZYDOZjxBNGygCDACfFKWAXU7/fURTRNrNBk6qr38GF2Jf1slO2PRAloZRo182TsgtZsp/q82LQcc2FYG9F4F3nZ729S/KoPpZ08aCLg4BhejXLu6E2svRDrBkSvGUHD/uto9JKE1+sE3KWR5kirC0VBrS7CX60h4qwrZKWYASZyN59yJsLtVyZvPBOsRaxowjt8R8Q73UxEv4t0WWJLfughQQ7vUgQaz4eXcjLsMTAgMBAAECggEAOppk4byUJBLvz8oMH6gH6b9SRAX4zvWp/bNyDTMeEk3CC+kjOgdWguqJBxGjzBsF9hjluBLQ6O2UByK9GSTm+PI7KiEKodMERjMbeqkZ6jyfX1D7KY6uxNG0BK2o121u0qfauRkN7OvEzxpRVDePGoCjmz6PNEVioRcpDXVdYq6O+JsyBwOBdYgZ4roDo2wGVK9Nt/XzGw0BTN96qoG8P/ElgyEo79vpdjJnbsO88I2GW9K5mc680s1rblaODEMP5VZIbBVbvMGISc2EU64VANFScpZJvSJZLrdPnyfAJSGb6+5o0PiAa1cvyaiI2DOrIf4cRlf/t67mtFpzf5rDQQKBgQCYIYvzOhVHKMXerq4ZMueBD7kRth0TBj/POS/Clvwgp5B4Vhd+9PonEBAhBRNBy7b/k1vLrGXAq8WRl9BZhUu3Xyk5BB1D5ysfWqIIQ/qKvvpejr8M0w53Fh74G7yeiq0AmsAEp4lOB7/CDHW+fmZ8Ub1vBhnmm2WpM5arC3kkSwKBgQCF/E3CsHJI25DSaiE2ftpgOsXHO8WwypPsz3/dZhvKvUKpprHwlhJlsVP/edJiNeyBwZD0PrwwTMfNOWxR90rh7654laZ8QGAADD0NNYzUmL8OekbxYnYfDNGOMrYMGZXK5TH59YqO3BI2/4JIsmoglD+s+sKuxy+fd1oFFNpPWQKBgBPxOdZNg+KLHr0dKudUu/I4LGt88vy+cfjpJzCb+DsTnCWaK4RR+sTKH0Mk1ixm1vtTxtHBLKmAGusF+qLxjUZhbBb0Sh3PnOCEUf9BYgN0G3/vuG2m8Rt9Q9wETsp9pUYSAx/ZEm+vJlz6oyiwiyC62llGdHi9YCs4/wQ3Ac9XAoGAY3nD/eTkpMUnS6FyETSzSzi3eEkfaDevBeW0yBq0TZygbraNa9Lvy8KRW58FnNbuRhQBW+Vr8OxAd1TH4D8awI4j2fE5jwx4efCcLz9v1LOnPcd4/mQc0MbCmrF5yZgBR4dMyIkNmy029NBU2UZlVtTaRcJTYlIOQHXrRtSJlNkCgYA4qU7x7PXe6Dj5OCr0MROy2saXIay4fA/X4T/+sTbszR/6v5kQ+hxExCY5OK49KwOIbR3X3igcMXiXexX5tgqPGEX0ET/Np3HR7xJACLJhLbLM6TfkV0VVuzXu8KjTIQt8nbu9PG7ozDaPwR8f9RV4dDXyLTNldusWiGLar9rFTw==");


        OneMoneyCrypto oneMoneyCrypto = new OneMoneyCrypto(
                "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAzT00cO3c0GKpFSRA2JTfYKiPfwthrG3Q1PRaOEm1rdBkGWEL3120Ukh/OBRPpzSJHgffyivWtdxUIREEFehdARG3Ru/nhehmPbzODLInVUXib6VTmyc+o9NssQwzuqyXtHCpFOAcZUyIliI12MREz3pWRFdU9vutPE7egBdiInzRdm5hC1z809Q/OA4HkosQqpvHF24Tmjfvj97gUY/zwrX0dY5PRsIlJjuV1K5zhXu3TDYbbC8Nyclmbsk1AYGS9kQKtJsYWaN4zIM8svz5IGT8Mg/FTARGKyhSXDR0lJ3ZvLYdvrVNu1XD5/OR6m+9Z1BbWeYPwXK5tGe9LEH2nQIDAQAB",
                "MIIEoQIBAAKCAQBPn1zw6flsKBnUMXv3BV5fRYDw8y6frRWxT9c+a1nZNrromfKkft37YK0m4mab21PL8Mch/YrrwsJwl4Mm4X6ei1OEQeuCDq4rOAg5mOTdqj5ZYDOZjxBNGygCDACfFKWAXU7/fURTRNrNBk6qr38GF2Jf1slO2PRAloZRo182TsgtZsp/q82LQcc2FYG9F4F3nZ729S/KoPpZ08aCLg4BhejXLu6E2svRDrBkSvGUHD/uto9JKE1+sE3KWR5kirC0VBrS7CX60h4qwrZKWYASZyN59yJsLtVyZvPBOsRaxowjt8R8Q73UxEv4t0WWJLfughQQ7vUgQaz4eXcjLsMTAgMBAAECggEAOppk4byUJBLvz8oMH6gH6b9SRAX4zvWp/bNyDTMeEk3CC+kjOgdWguqJBxGjzBsF9hjluBLQ6O2UByK9GSTm+PI7KiEKodMERjMbeqkZ6jyfX1D7KY6uxNG0BK2o121u0qfauRkN7OvEzxpRVDePGoCjmz6PNEVioRcpDXVdYq6O+JsyBwOBdYgZ4roDo2wGVK9Nt/XzGw0BTN96qoG8P/ElgyEo79vpdjJnbsO88I2GW9K5mc680s1rblaODEMP5VZIbBVbvMGISc2EU64VANFScpZJvSJZLrdPnyfAJSGb6+5o0PiAa1cvyaiI2DOrIf4cRlf/t67mtFpzf5rDQQKBgQCYIYvzOhVHKMXerq4ZMueBD7kRth0TBj/POS/Clvwgp5B4Vhd+9PonEBAhBRNBy7b/k1vLrGXAq8WRl9BZhUu3Xyk5BB1D5ysfWqIIQ/qKvvpejr8M0w53Fh74G7yeiq0AmsAEp4lOB7/CDHW+fmZ8Ub1vBhnmm2WpM5arC3kkSwKBgQCF/E3CsHJI25DSaiE2ftpgOsXHO8WwypPsz3/dZhvKvUKpprHwlhJlsVP/edJiNeyBwZD0PrwwTMfNOWxR90rh7654laZ8QGAADD0NNYzUmL8OekbxYnYfDNGOMrYMGZXK5TH59YqO3BI2/4JIsmoglD+s+sKuxy+fd1oFFNpPWQKBgBPxOdZNg+KLHr0dKudUu/I4LGt88vy+cfjpJzCb+DsTnCWaK4RR+sTKH0Mk1ixm1vtTxtHBLKmAGusF+qLxjUZhbBb0Sh3PnOCEUf9BYgN0G3/vuG2m8Rt9Q9wETsp9pUYSAx/ZEm+vJlz6oyiwiyC62llGdHi9YCs4/wQ3Ac9XAoGAY3nD/eTkpMUnS6FyETSzSzi3eEkfaDevBeW0yBq0TZygbraNa9Lvy8KRW58FnNbuRhQBW+Vr8OxAd1TH4D8awI4j2fE5jwx4efCcLz9v1LOnPcd4/mQc0MbCmrF5yZgBR4dMyIkNmy029NBU2UZlVtTaRcJTYlIOQHXrRtSJlNkCgYA4qU7x7PXe6Dj5OCr0MROy2saXIay4fA/X4T/+sTbszR/6v5kQ+hxExCY5OK49KwOIbR3X3igcMXiXexX5tgqPGEX0ET/Np3HR7xJACLJhLbLM6TfkV0VVuzXu8KjTIQt8nbu9PG7ozDaPwR8f9RV4dDXyLTNldusWiGLar9rFTw==");


        String encryptData = oneMoneyCrypto.encryptPayload(objectMapper.writeValueAsString(oneMoneyTransactionRequestDto), randomAesKey);
        String encryptKey = oneMoneyCrypto.encryptSecretKey(randomAesKey);
        String signedData = OneMoneyCrypto.signWithSha256(objectMapper.writeValueAsString(oneMoneyTransactionRequestDto));

        // Create an instance of C2BPushRequestDto using the builder pattern
        final C2BPushRequestDto c2bPushRequestDto = C2BPushRequestDto.builder()
                .timestamp(Instant.now().getEpochSecond() + "000")
                .random(Instant.now().getEpochSecond() + "000")
                .language("en")
                .encryptKeyId("Yal@123")
                .merNo("1887984494234583044")
                .encryptData(encryptData)
                .encryptKey(encryptKey)
                .signData(signedData)
                .build();

        log.debug("pay c2bPushRequestDto:{}", objectMapper.writeValueAsString(c2bPushRequestDto));

        var response = oneMoneyFeignClient.initiateC2BPayment(c2bPushRequestDto);

        CBSPushResponse cbsPushResponse = objectMapper.readValue(response, CBSPushResponse.class);

        if (cbsPushResponse.getSuccess()) {

            String secretNewKey = oneMoneyCrypto.decryptSecretKey(cbsPushResponse.getEncryptKey());
            String resPayload = oneMoneyCrypto.decryptResPayload(cbsPushResponse.getData(), secretNewKey);


            var result = objectMapper.readValue(resPayload, InitiatePushResponse.class);

            return result;
        }

        throw new RuntimeException(cbsPushResponse.getMessage());
    }

    public InitiatePushResponse checkStatus(String transOrderNo) throws JsonProcessingException, NoSuchAlgorithmException, InvalidKeySpecException {

        final OneMoneyTransactionStatusRequestDto oneMoneyTransactionRequestDto = new OneMoneyTransactionStatusRequestDto();
        oneMoneyTransactionRequestDto.setTransactionOrderNumber(transOrderNo);

        log.info("pay oneMoneyTransactionRequestDto:{}", objectMapper.writeValueAsString(oneMoneyTransactionRequestDto));

        final String randomAesKey = RandomUtil.randomString(16);

        log.info("randomAesKey:{}", randomAesKey);


        Cryptography cry = new Cryptography(
                "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAzT00cO3c0GKpFSRA2JTfYKiPfwthrG3Q1PRaOEm1rdBkGWEL3120Ukh/OBRPpzSJHgffyivWtdxUIREEFehdARG3Ru/nhehmPbzODLInVUXib6VTmyc+o9NssQwzuqyXtHCpFOAcZUyIliI12MREz3pWRFdU9vutPE7egBdiInzRdm5hC1z809Q/OA4HkosQqpvHF24Tmjfvj97gUY/zwrX0dY5PRsIlJjuV1K5zhXu3TDYbbC8Nyclmbsk1AYGS9kQKtJsYWaN4zIM8svz5IGT8Mg/FTARGKyhSXDR0lJ3ZvLYdvrVNu1XD5/OR6m+9Z1BbWeYPwXK5tGe9LEH2nQIDAQAB",
                "MIIEoQIBAAKCAQBPn1zw6flsKBnUMXv3BV5fRYDw8y6frRWxT9c+a1nZNrromfKkft37YK0m4mab21PL8Mch/YrrwsJwl4Mm4X6ei1OEQeuCDq4rOAg5mOTdqj5ZYDOZjxBNGygCDACfFKWAXU7/fURTRNrNBk6qr38GF2Jf1slO2PRAloZRo182TsgtZsp/q82LQcc2FYG9F4F3nZ729S/KoPpZ08aCLg4BhejXLu6E2svRDrBkSvGUHD/uto9JKE1+sE3KWR5kirC0VBrS7CX60h4qwrZKWYASZyN59yJsLtVyZvPBOsRaxowjt8R8Q73UxEv4t0WWJLfughQQ7vUgQaz4eXcjLsMTAgMBAAECggEAOppk4byUJBLvz8oMH6gH6b9SRAX4zvWp/bNyDTMeEk3CC+kjOgdWguqJBxGjzBsF9hjluBLQ6O2UByK9GSTm+PI7KiEKodMERjMbeqkZ6jyfX1D7KY6uxNG0BK2o121u0qfauRkN7OvEzxpRVDePGoCjmz6PNEVioRcpDXVdYq6O+JsyBwOBdYgZ4roDo2wGVK9Nt/XzGw0BTN96qoG8P/ElgyEo79vpdjJnbsO88I2GW9K5mc680s1rblaODEMP5VZIbBVbvMGISc2EU64VANFScpZJvSJZLrdPnyfAJSGb6+5o0PiAa1cvyaiI2DOrIf4cRlf/t67mtFpzf5rDQQKBgQCYIYvzOhVHKMXerq4ZMueBD7kRth0TBj/POS/Clvwgp5B4Vhd+9PonEBAhBRNBy7b/k1vLrGXAq8WRl9BZhUu3Xyk5BB1D5ysfWqIIQ/qKvvpejr8M0w53Fh74G7yeiq0AmsAEp4lOB7/CDHW+fmZ8Ub1vBhnmm2WpM5arC3kkSwKBgQCF/E3CsHJI25DSaiE2ftpgOsXHO8WwypPsz3/dZhvKvUKpprHwlhJlsVP/edJiNeyBwZD0PrwwTMfNOWxR90rh7654laZ8QGAADD0NNYzUmL8OekbxYnYfDNGOMrYMGZXK5TH59YqO3BI2/4JIsmoglD+s+sKuxy+fd1oFFNpPWQKBgBPxOdZNg+KLHr0dKudUu/I4LGt88vy+cfjpJzCb+DsTnCWaK4RR+sTKH0Mk1ixm1vtTxtHBLKmAGusF+qLxjUZhbBb0Sh3PnOCEUf9BYgN0G3/vuG2m8Rt9Q9wETsp9pUYSAx/ZEm+vJlz6oyiwiyC62llGdHi9YCs4/wQ3Ac9XAoGAY3nD/eTkpMUnS6FyETSzSzi3eEkfaDevBeW0yBq0TZygbraNa9Lvy8KRW58FnNbuRhQBW+Vr8OxAd1TH4D8awI4j2fE5jwx4efCcLz9v1LOnPcd4/mQc0MbCmrF5yZgBR4dMyIkNmy029NBU2UZlVtTaRcJTYlIOQHXrRtSJlNkCgYA4qU7x7PXe6Dj5OCr0MROy2saXIay4fA/X4T/+sTbszR/6v5kQ+hxExCY5OK49KwOIbR3X3igcMXiXexX5tgqPGEX0ET/Np3HR7xJACLJhLbLM6TfkV0VVuzXu8KjTIQt8nbu9PG7ozDaPwR8f9RV4dDXyLTNldusWiGLar9rFTw==");


        OneMoneyCrypto oneMoneyCrypto = new OneMoneyCrypto(
                "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAzT00cO3c0GKpFSRA2JTfYKiPfwthrG3Q1PRaOEm1rdBkGWEL3120Ukh/OBRPpzSJHgffyivWtdxUIREEFehdARG3Ru/nhehmPbzODLInVUXib6VTmyc+o9NssQwzuqyXtHCpFOAcZUyIliI12MREz3pWRFdU9vutPE7egBdiInzRdm5hC1z809Q/OA4HkosQqpvHF24Tmjfvj97gUY/zwrX0dY5PRsIlJjuV1K5zhXu3TDYbbC8Nyclmbsk1AYGS9kQKtJsYWaN4zIM8svz5IGT8Mg/FTARGKyhSXDR0lJ3ZvLYdvrVNu1XD5/OR6m+9Z1BbWeYPwXK5tGe9LEH2nQIDAQAB",
                "MIIEoQIBAAKCAQBPn1zw6flsKBnUMXv3BV5fRYDw8y6frRWxT9c+a1nZNrromfKkft37YK0m4mab21PL8Mch/YrrwsJwl4Mm4X6ei1OEQeuCDq4rOAg5mOTdqj5ZYDOZjxBNGygCDACfFKWAXU7/fURTRNrNBk6qr38GF2Jf1slO2PRAloZRo182TsgtZsp/q82LQcc2FYG9F4F3nZ729S/KoPpZ08aCLg4BhejXLu6E2svRDrBkSvGUHD/uto9JKE1+sE3KWR5kirC0VBrS7CX60h4qwrZKWYASZyN59yJsLtVyZvPBOsRaxowjt8R8Q73UxEv4t0WWJLfughQQ7vUgQaz4eXcjLsMTAgMBAAECggEAOppk4byUJBLvz8oMH6gH6b9SRAX4zvWp/bNyDTMeEk3CC+kjOgdWguqJBxGjzBsF9hjluBLQ6O2UByK9GSTm+PI7KiEKodMERjMbeqkZ6jyfX1D7KY6uxNG0BK2o121u0qfauRkN7OvEzxpRVDePGoCjmz6PNEVioRcpDXVdYq6O+JsyBwOBdYgZ4roDo2wGVK9Nt/XzGw0BTN96qoG8P/ElgyEo79vpdjJnbsO88I2GW9K5mc680s1rblaODEMP5VZIbBVbvMGISc2EU64VANFScpZJvSJZLrdPnyfAJSGb6+5o0PiAa1cvyaiI2DOrIf4cRlf/t67mtFpzf5rDQQKBgQCYIYvzOhVHKMXerq4ZMueBD7kRth0TBj/POS/Clvwgp5B4Vhd+9PonEBAhBRNBy7b/k1vLrGXAq8WRl9BZhUu3Xyk5BB1D5ysfWqIIQ/qKvvpejr8M0w53Fh74G7yeiq0AmsAEp4lOB7/CDHW+fmZ8Ub1vBhnmm2WpM5arC3kkSwKBgQCF/E3CsHJI25DSaiE2ftpgOsXHO8WwypPsz3/dZhvKvUKpprHwlhJlsVP/edJiNeyBwZD0PrwwTMfNOWxR90rh7654laZ8QGAADD0NNYzUmL8OekbxYnYfDNGOMrYMGZXK5TH59YqO3BI2/4JIsmoglD+s+sKuxy+fd1oFFNpPWQKBgBPxOdZNg+KLHr0dKudUu/I4LGt88vy+cfjpJzCb+DsTnCWaK4RR+sTKH0Mk1ixm1vtTxtHBLKmAGusF+qLxjUZhbBb0Sh3PnOCEUf9BYgN0G3/vuG2m8Rt9Q9wETsp9pUYSAx/ZEm+vJlz6oyiwiyC62llGdHi9YCs4/wQ3Ac9XAoGAY3nD/eTkpMUnS6FyETSzSzi3eEkfaDevBeW0yBq0TZygbraNa9Lvy8KRW58FnNbuRhQBW+Vr8OxAd1TH4D8awI4j2fE5jwx4efCcLz9v1LOnPcd4/mQc0MbCmrF5yZgBR4dMyIkNmy029NBU2UZlVtTaRcJTYlIOQHXrRtSJlNkCgYA4qU7x7PXe6Dj5OCr0MROy2saXIay4fA/X4T/+sTbszR/6v5kQ+hxExCY5OK49KwOIbR3X3igcMXiXexX5tgqPGEX0ET/Np3HR7xJACLJhLbLM6TfkV0VVuzXu8KjTIQt8nbu9PG7ozDaPwR8f9RV4dDXyLTNldusWiGLar9rFTw==");


        String encryptData = oneMoneyCrypto.encryptPayload(objectMapper.writeValueAsString(oneMoneyTransactionRequestDto), randomAesKey);
        String encryptKey = oneMoneyCrypto.encryptSecretKey(randomAesKey);
        String signedData = OneMoneyCrypto.signWithSha256(objectMapper.writeValueAsString(oneMoneyTransactionRequestDto));

        // Create an instance of C2BPushRequestDto using the builder pattern
        final C2BPushRequestDto c2bPushRequestDto = C2BPushRequestDto.builder()
                .timestamp(Instant.now().getEpochSecond() + "000")
                .random(Instant.now().getEpochSecond() + "000")
                .language("en")
                .encryptKeyId("Yal@123")
                .merNo("1887984494234583044")
                .encryptData(encryptData)
                .encryptKey(encryptKey)
                .signData(signedData)
                .build();

        log.debug("pay c2bPushRequestDto:{}", objectMapper.writeValueAsString(c2bPushRequestDto));

        var response = oneMoneyFeignClient.queryTransactionStatus(c2bPushRequestDto);

        CBSPushResponse cbsPushResponse = objectMapper.readValue(response, CBSPushResponse.class);

        if (cbsPushResponse.getSuccess()) {

            String secretNewKey = oneMoneyCrypto.decryptSecretKey(cbsPushResponse.getEncryptKey());
            String resPayload = oneMoneyCrypto.decryptResPayload(cbsPushResponse.getData(), secretNewKey);
            var result = objectMapper.readValue(resPayload, InitiatePushResponse.class);

            return result;
        }

        throw new RuntimeException(cbsPushResponse.getMessage());
    }
}
