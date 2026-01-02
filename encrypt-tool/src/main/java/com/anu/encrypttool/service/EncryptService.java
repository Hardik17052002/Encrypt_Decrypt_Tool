package com.anu.encrypttool.service;

import org.springframework.stereotype.Service;

@Service
public class EncryptService {
	public String encrypt(String plainText) {
		if (plainText == null)
			return "";
		StringBuilder sb = new StringBuilder();
		for (char c : plainText.toCharArray()) {
			sb.append((char)(c+1));
		}
		return sb.toString();
	}
	public String decrypt(String cipherText) {
		if (cipherText == null)
			return "";
		StringBuilder sb = new StringBuilder();
		for (char c: cipherText.toCharArray()) {
			sb.append((char)(c-1));
		}
		return sb.toString();
	}
	public byte[] encryptFileBytes(byte[] bytes) {
	    if (bytes == null) {
	        return null;
	    }
	    byte[] result = new byte[bytes.length];
	    for (int i = 0; i < bytes.length; i++) {
	        result[i] = (byte) (bytes[i] + 1);   // simple Caesar shift on bytes
	    }
	    return result;
	}

	public byte[] decryptFileBytes(byte[] bytes) {
	    if (bytes == null) {
	        return null;
	    }
	    byte[] result = new byte[bytes.length];
	    for (int i = 0; i < bytes.length; i++) {
	        result[i] = (byte) (bytes[i] - 1);
	    }
	    return result;
	}


}
