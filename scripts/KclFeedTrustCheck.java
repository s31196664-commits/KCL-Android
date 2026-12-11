package com.tungsten.fcl.kcl;

import java.net.URI;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class KclFeedTrustCheck {
    public static void main(String[] args) throws Exception {
        var keys = KeyPairGenerator.getInstance("RSA");
        keys.initialize(2048);
        var pair = keys.generateKeyPair();
        byte[] payload = "{\"versionCode\":101}".getBytes(StandardCharsets.UTF_8);
        var signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(pair.getPrivate());
        signer.update(payload);
        byte[] sig = signer.sign();
        String key = Base64.getEncoder().encodeToString(pair.getPublic().getEncoded());
        require(KclFeedTrust.verify(payload, sig, key));
        payload[0] = 'x';
        require(!KclFeedTrust.verify(payload, sig, key));
        String origin = "http://8.137.216.136:10004";
        String path = "/p/杂项/kcl手机启动器/update.json";
        require(KclFeedTrust.isDownloadUri(URI.create(origin + path + "?sign=test"), "update.json"));
        require(!KclFeedTrust.isDownloadUri(URI.create("http://8.137.216.136.example:10004" + path), "update.json"));
        require(!KclFeedTrust.isDownloadUri(URI.create(origin + "/p/杂项/kcl手机启动器/%2e%2e/update.json"), "update.json"));
        require(!KclFeedTrust.isDownloadUri(URI.create(origin + path + "#fragment"), "update.json"));
        require(KclFeedTrust.apkName("1.0.1").equals("KCL-Android-1.0.1-arm64.apk"));
        try { KclFeedTrust.apkName("../1.0.1"); throw new AssertionError("Path traversal accepted"); }
        catch (IllegalArgumentException expected) { }
        System.out.println("Signature, tampering, NAS URL and APK filename checks passed");
    }

    private static void require(boolean test) {
        if (!test) throw new AssertionError();
    }
}
