package com.tungsten.fcl.kcl;

import java.net.URI;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

final class KclFeedTrust {
    static final String HOST = "8.137.216.136";
    static final int PORT = 10004;
    static final String FOLDER = "/杂项/kcl手机启动器/";

    private KclFeedTrust() {}

    static boolean verify(byte[] data, byte[] signature, String publicKey) throws GeneralSecurityException {
        var keySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(publicKey));
        var verifier = Signature.getInstance("SHA256withRSA");
        verifier.initVerify(KeyFactory.getInstance("RSA").generatePublic(keySpec));
        verifier.update(data);
        return verifier.verify(signature);
    }

    static String apkName(String version) {
        if (!version.matches("\\d{1,5}\\.\\d{1,5}\\.\\d{1,5}")) {
            throw new IllegalArgumentException("Invalid update version");
        }
        return "KCL-Android-" + version + "-arm64.apk";
    }

    static boolean isDownloadUri(URI uri, String name) {
        String scheme = uri.getScheme();
        return ("http".equals(scheme) || "https".equals(scheme))
                && HOST.equals(uri.getHost()) && uri.getPort() == PORT
                && uri.getUserInfo() == null && uri.getFragment() == null
                && (("/p" + FOLDER + name).equals(uri.getPath()) || ("/d" + FOLDER + name).equals(uri.getPath()));
    }
}
