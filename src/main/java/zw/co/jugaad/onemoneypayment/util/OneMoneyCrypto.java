package zw.co.jugaad.onemoneypayment.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.Mode;
import cn.hutool.crypto.asymmetric.AsymmetricAlgorithm;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.crypto.digest.DigestAlgorithm;
import cn.hutool.crypto.digest.Digester;
import cn.hutool.crypto.symmetric.AES;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class OneMoneyCrypto {
    private final String publicKey;
    private final String privateKey;
    private final Base64.Encoder base64Encoder = Base64.getEncoder();
    private final Base64.Decoder base64Decoder = Base64.getDecoder();

    public OneMoneyCrypto(String publicKey, String privateKey) {
        this.publicKey = publicKey;
        this.privateKey = privateKey;
    }

    public String encryptPayload(String payload, String secretKey) {
        AES aes = new AES(Mode.ECB.name(), "PKCS7Padding", secretKey.getBytes(StandardCharsets.UTF_8));
        byte[] payloadBytes = payload.getBytes(StandardCharsets.UTF_8);
        payload = base64Encoder.encodeToString(aes.encrypt(payloadBytes));
        return base64Encoder.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }

    public String encryptSecretKey(String secretKey) throws NoSuchAlgorithmException, InvalidKeySpecException {
        PublicKey publicKey = KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(this.publicKey)));
        RSA rsa = new RSA(AsymmetricAlgorithm.RSA_ECB_PKCS1.getValue(), null, publicKey);
        byte[] secretKeyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        secretKey = base64Encoder.encodeToString(rsa.encrypt(secretKeyBytes, KeyType.PublicKey));
        return base64Encoder.encodeToString(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String decryptSecretKey(String cipherText) throws NoSuchAlgorithmException, InvalidKeySpecException {
        PrivateKey privateKey = KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(this.privateKey)));
        RSA rsa = new RSA(AsymmetricAlgorithm.RSA_ECB_PKCS1.getValue(), privateKey, null);
        cipherText = new String(base64Decoder.decode(cipherText), StandardCharsets.UTF_8);
        return new String(rsa.decrypt(base64Decoder.decode(cipherText), KeyType.PrivateKey), StandardCharsets.UTF_8);
    }

    public String decryptResPayload(String payload, String secretKey) {
        AES aes = new AES(Mode.ECB.name(), "PKCS7Padding", secretKey.getBytes(StandardCharsets.UTF_8));
        payload = new String(base64Decoder.decode(payload), StandardCharsets.UTF_8);
        payload = payload.replaceAll("\r\n", "");
        byte[] payloadBytes = base64Decoder.decode(payload);
        return new String(aes.decrypt(payloadBytes), StandardCharsets.UTF_8);
    }

    public static String signWithSha256(String content) {
        Digester sha256 = new Digester(DigestAlgorithm.SHA256);
        return sha256.digestHex(content);
    }

    public static boolean verifyWithSha256(String content, String sign) {
        if (!StrUtil.isEmpty(content) && !StrUtil.isEmpty(sign)) {
            Digester sha256 = new Digester(DigestAlgorithm.SHA256);
            String sha256Sign = sha256.digestHex(content);
            return sign.equalsIgnoreCase(sha256Sign);
        } else {
            return false;
        }
    }
}
