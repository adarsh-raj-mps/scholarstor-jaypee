package com.mps.book.util;

import java.security.Key;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AESCryptUtils {
	private static final Logger log = LogManager.getLogger(AESCryptUtils.class);
	private static final String ALGORITHM = "AES";

	private static final byte[] SALT = "DMJIPAEAELEAMPST".getBytes();

	public String decrypt(String cryptedText) throws Exception {

		if (cryptedText == null) {
			return null;
		}

		Key salt = getSalt();
		try {
			Cipher cipher = Cipher.getInstance(ALGORITHM);
			cipher.init(Cipher.DECRYPT_MODE, salt);
			byte[] decodedValue = Base64.getDecoder().decode(cryptedText.getBytes());
			byte[] decValue = cipher.doFinal(decodedValue);
			return new String(decValue);
		} catch (Exception e) {
			log.error(e.getMessage());
		}
		return null;
	}
	// Add for  Cipla API User name Encryption Internally.
	public  String encrypt(String cryptedText)
    {
        try
        {
        	if (cryptedText == null) {
    			return null;
    		}

    		Key salt = getSalt();
    		Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, salt);
            return Base64.getEncoder().encodeToString(cipher.doFinal(cryptedText.getBytes()));
        }
        catch (Exception e)
        {
            System.out.println("Error while encrypting: " + e.toString());
        }
        return null;
    }
	Key getSalt() {
		return new SecretKeySpec(SALT, ALGORITHM);
	}

}
