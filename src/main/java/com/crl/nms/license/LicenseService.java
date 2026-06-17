package com.crl.nms.license;

import org.springframework.stereotype.Service;

import java.security.PublicKey;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

@Service
public class LicenseService {

    public boolean validateLicense(String licenseData, String signature, String publicKeyString) throws Exception {
        String [] parts= licenseData.split (":");
        String expirationDate = parts[2];
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate expirationDateTime = LocalDate.parse(expirationDate, formatter);
        LocalDate currentDate=LocalDate.now ();
        if(currentDate.isAfter (expirationDateTime)){
            return false;
        }
        PublicKey publicKey = ECCSignature.decodePublicKey(publicKeyString);
        byte[] signatureBytes = Base64.getDecoder().decode(signature);
        return ECCSignature.verifySignature(licenseData.getBytes(), signatureBytes, publicKey);
    }
}
