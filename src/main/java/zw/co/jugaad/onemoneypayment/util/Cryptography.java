package zw.co.jugaad.onemoneypayment.util;


import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Random;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import zw.co.jugaad.onemoneypayment.pojo.BaseReqDTO;

public class Cryptography {
    private final String publicKey;
    private final String privateKey;

    public Cryptography(String publicKey, String privateKey) {
        Security.addProvider(new BouncyCastleProvider());
        this.privateKey = privateKey;
        this.publicKey = publicKey;
    }

    public BaseReqDTO encryptPayload(String content, String aesKey) {

        try {
            PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(
                    new X509EncodedKeySpec(Base64.getDecoder().decode(this.publicKey))
            );

            PrivateKey privateKey = KeyFactory.getInstance("RSA").generatePrivate(
                    new PKCS8EncodedKeySpec(Base64.getDecoder().decode(this.privateKey))
            );

            SecretKey secretKey = new SecretKeySpec(aesKey.getBytes(StandardCharsets.UTF_8), 0, aesKey.length(), "AES");
//            System.out.println(aesKey + " AES Key Length: " + aesKey.length());
            String encryptKey = getEncryptedKey(aesKey, publicKey);
//            System.out.println(encryptKey + " " + encryptKey.length());
            String encryptData = encryptData(content, secretKey);
            String signData = sha256Sign(content);

            BaseReqDTO baseReqDTO = new BaseReqDTO();
            baseReqDTO.setEncryptData(encryptData);
            baseReqDTO.setEncryptKey(encryptKey);
            baseReqDTO.setSignData(signData);

            return baseReqDTO;
        } catch (Exception ex) {
            System.out.println("Exception encrypting payload for request" + ex.getMessage());
            return null;
        }
    }

    private String randomString(int strLen) {
        byte[] array = new byte[strLen];
        new Random().nextBytes(array);
        return Base64.getEncoder().encodeToString(array);
    }

    public String getEncryptedKey(String plainKey, PublicKey publicKey) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        Cipher encryptCypher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        encryptCypher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] plainKeyBytes = plainKey.getBytes(StandardCharsets.UTF_8);
        byte[] encryptedKeyBytes = encryptCypher.doFinal(plainKeyBytes);
        return Base64.getEncoder().encodeToString(encryptedKeyBytes);
    }

    public String getPlainKey(String encryptedKey, PrivateKey privateKey) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        Cipher decryptCypher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        decryptCypher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] encryptedKeyBytes = Base64.getDecoder().decode(encryptedKey);
        byte[] plainKeyBytes = decryptCypher.doFinal(encryptedKeyBytes);
        return Base64.getEncoder().encodeToString(plainKeyBytes);
    }

    public String encryptData(String content, SecretKey key) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, NoSuchProviderException {
        Cipher encryptCipher = Cipher.getInstance("AES/ECB/PKCS7Padding", "BC");
        encryptCipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] plainContentBytes = content.getBytes(StandardCharsets.UTF_8);
        byte[] encryptedContentBytes = encryptCipher.doFinal(plainContentBytes);
        return Base64.getEncoder().encodeToString(encryptedContentBytes);
    }

    public String decryptData(String encryptedContent, SecretKey key) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        Cipher decryptCipher = Cipher.getInstance("AES/ECB/PKCS7Padding");
        decryptCipher.init(Cipher.DECRYPT_MODE, key);

        encryptedContent = new String(Base64.getDecoder().decode(encryptedContent), StandardCharsets.UTF_8);
        encryptedContent = encryptedContent.replaceAll("\r\n", "");

        byte[] encryptedContentBytes = encryptedContent.getBytes(StandardCharsets.UTF_8);
        byte[] plainContentBytes = decryptCipher.doFinal(encryptedContentBytes);
        return Base64.getEncoder().encodeToString(plainContentBytes);
    }

    public static String encryptCredential(String credential) throws IOException, NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, URISyntaxException {
//        Get key file contents as byte
        byte[] keyBytes = "slrhxxsa9k2oqduntt4j9p1a".getBytes();

//        create spec key
        SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, "TripleDES");

//        encrypting credential
        Cipher encryptCipher = Cipher.getInstance("TripleDES/ECB/PKCS5Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

        byte[] credentialBytes = credential.getBytes(StandardCharsets.UTF_8);
        byte[] encryptedCredentialByte = encryptCipher.doFinal(credentialBytes);

        return Base64.getEncoder().encodeToString(encryptedCredentialByte);
    }

    public String sha256Sign(String content) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
