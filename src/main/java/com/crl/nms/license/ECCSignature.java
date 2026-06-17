package com.crl.nms.license;

import java.security.*;
import java.security.spec.EncodedKeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class ECCSignature {

    public static byte[] signData(byte[] data, PrivateKey privateKey) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        Signature signature = Signature.getInstance ("SHA256withECDSA");
        signature.initSign (privateKey);
        signature.update (data);
        return signature.sign ();
    }

    public static boolean verifySignature(byte[] data, byte[] signatureBytes, PublicKey publicKey) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        Signature signature = Signature.getInstance ("SHA256withECDSA");
        signature.initVerify (publicKey);
        signature.update (data);
        return signature.verify (signatureBytes);
    }

    public static PublicKey decodePublicKey(String publicKeyString) throws Exception {
        byte[] publicKeyBytes = Base64.getDecoder ().decode (publicKeyString);
        KeyFactory keyFactory = KeyFactory.getInstance ("EC");
        EncodedKeySpec publicKeySpec = new X509EncodedKeySpec (publicKeyBytes);
        return keyFactory.generatePublic (publicKeySpec);
    }

    public static PrivateKey decodePrivateKey(String privateKeyString) throws Exception {
        byte[] privateKeyBytes = Base64.getDecoder ().decode (privateKeyString);
        KeyFactory keyFactory = KeyFactory.getInstance ("EC");
        EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec (privateKeyBytes);
        return keyFactory.generatePrivate (privateKeySpec);
    }
}
