package com.aiyakuaile.clonespace.engine.core.device;

import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * A stable fake device identity for one clone space.
 *
 * Generated once from a catalog of real, popular models so every field is
 * internally consistent (brand / model / device / fingerprint / Android
 * version all belong to the same phone), with randomized identifiers
 * (ANDROID_ID, IMEI, IMSI, ICCID, MAC, serial). Persisted per space by
 * {@link DeviceProfileManager}; every app in the space sees the same
 * identity, different spaces see different identities.
 */
public class DeviceProfile {

    // Device identity (from catalog)
    public String brand;
    public String manufacturer;
    public String model;
    public String device;
    public String product;
    public String board;
    public String hardware;
    public String fingerprint;
    public String buildId;
    public String display;
    public String release;
    public int sdk;
    public String securityPatch;
    public String tac;

    // Randomized identifiers
    public String androidId;
    public String imei;
    public String imei2;
    public String imsi;
    public String iccid;
    public String simSerial;
    public String macAddress;
    public String serial;
    public String operatorNumeric;
    public String operatorName;

    private static class CatalogEntry {
        final String brand, manufacturer, model, device, product, board, hardware;
        final String fingerprint, buildId, display, release, securityPatch, tac;
        final int sdk;

        CatalogEntry(String brand, String manufacturer, String model, String device,
                     String product, String board, String hardware, String fingerprint,
                     String buildId, String display, String release, int sdk,
                     String securityPatch, String tac) {
            this.brand = brand;
            this.manufacturer = manufacturer;
            this.model = model;
            this.device = device;
            this.product = product;
            this.board = board;
            this.hardware = hardware;
            this.fingerprint = fingerprint;
            this.buildId = buildId;
            this.display = display;
            this.release = release;
            this.sdk = sdk;
            this.securityPatch = securityPatch;
            this.tac = tac;
        }
    }

    private static final CatalogEntry[] CATALOG = {
            new CatalogEntry("Xiaomi", "Xiaomi", "23127PN0CC", "houji", "houji", "pineapple", "qcom",
                    "Xiaomi/houji/houji:14/UKQ1.230804.001/V816.0.5.0.UNCCNXM:user/release-keys",
                    "UKQ1.230804.001", "UKQ1.230804.001", "14", 34, "2024-01-01", "86123456"),
            new CatalogEntry("Redmi", "Xiaomi", "2311DRK48C", "manet", "manet", "kalama", "qcom",
                    "Redmi/manet/manet:14/UKQ1.230804.001/V816.0.3.0.UNMCNXM:user/release-keys",
                    "UKQ1.230804.001", "UKQ1.230804.001", "14", 34, "2023-12-01", "86234567"),
            new CatalogEntry("google", "Google", "Pixel 8", "shiba", "shiba", "zuma", "zuma",
                    "google/shiba/shiba:14/AP1A.240305.019.A1/11356764:user/release-keys",
                    "AP1A.240305.019.A1", "AP1A.240305.019.A1", "14", 34, "2024-03-05", "35345678"),
            new CatalogEntry("google", "Google", "Pixel 7", "panther", "panther", "gs201", "gs201",
                    "google/panther/panther:13/TQ3A.230901.001/10750268:user/release-keys",
                    "TQ3A.230901.001", "TQ3A.230901.001", "13", 33, "2023-09-05", "35456789"),
            new CatalogEntry("samsung", "samsung", "SM-S9110", "dm1q", "dm1qxxx", "kalama", "qcom",
                    "samsung/dm1qxxx/dm1q:13/TP1A.220624.014/S9110ZCU2AWF1:user/release-keys",
                    "TP1A.220624.014", "TP1A.220624.014.S9110ZCU2AWF1", "13", 33, "2023-06-01", "35567890"),
            new CatalogEntry("samsung", "samsung", "SM-S9210", "e1q", "e1qxxx", "pineapple", "qcom",
                    "samsung/e1qxxx/e1q:14/UP1A.231005.007/S9210ZCU1AXB5:user/release-keys",
                    "UP1A.231005.007", "UP1A.231005.007.S9210ZCU1AXB5", "14", 34, "2024-02-01", "35678901"),
            new CatalogEntry("OPPO", "OPPO", "PHZ110", "OP5A41", "PHZ110", "mt6989", "mt6989",
                    "OPPO/PHZ110/OP5A41:14/UKQ1.231108.001/V14.0.1:user/release-keys",
                    "UKQ1.231108.001", "PHZ110_14.0.0.801(CN01)", "14", 34, "2024-01-05", "86789012"),
            new CatalogEntry("vivo", "vivo", "V2309A", "PD2309", "PD2309", "mt6989", "mt6989",
                    "vivo/PD2309/PD2309:14/UP1A.231005.007/compiler:user/release-keys",
                    "UP1A.231005.007", "PD2309_A_14.0.10.3.W10", "14", 34, "2024-01-01", "86890123"),
            new CatalogEntry("OnePlus", "OnePlus", "PJD110", "OP595DL1", "PJD110", "pineapple", "qcom",
                    "OnePlus/PJD110/OP595DL1:14/UKQ1.230924.001/V14.0.0:user/release-keys",
                    "UKQ1.230924.001", "PJD110_14.0.0.701(CN01)", "14", 34, "2024-01-01", "86901234"),
            new CatalogEntry("HONOR", "HONOR", "BVL-AN00", "HNBVL", "BVL-AN00", "pineapple", "qcom",
                    "HONOR/BVL-AN00/HNBVL:14/UKQ1.230924.001/8.0.0.118:user/release-keys",
                    "UKQ1.230924.001", "BVL-AN00 8.0.0.118(C00E115R8P1)", "14", 34, "2024-01-01", "86012345"),
    };

    // MCC+MNC / operator pairs (China carriers)
    private static final String[][] OPERATORS = {
            {"46000", "China Mobile"},
            {"46001", "China Unicom"},
            {"46011", "China Telecom"},
    };

    public static DeviceProfile generate() {
        SecureRandom random = new SecureRandom();
        CatalogEntry entry = CATALOG[random.nextInt(CATALOG.length)];
        DeviceProfile profile = new DeviceProfile();
        profile.brand = entry.brand;
        profile.manufacturer = entry.manufacturer;
        profile.model = entry.model;
        profile.device = entry.device;
        profile.product = entry.product;
        profile.board = entry.board;
        profile.hardware = entry.hardware;
        profile.fingerprint = entry.fingerprint;
        profile.buildId = entry.buildId;
        profile.display = entry.display;
        profile.release = entry.release;
        profile.sdk = entry.sdk;
        profile.securityPatch = entry.securityPatch;
        profile.tac = entry.tac;

        profile.androidId = randomHex(random, 16);
        profile.imei = makeImei(random, entry.tac);
        profile.imei2 = makeImei(random, entry.tac);
        String[] operator = OPERATORS[random.nextInt(OPERATORS.length)];
        profile.operatorNumeric = operator[0];
        profile.operatorName = operator[1];
        profile.imsi = operator[0] + randomDigits(random, 10);
        profile.iccid = makeIccid(random, operator[0]);
        profile.simSerial = profile.iccid;
        profile.macAddress = makeMac(random);
        profile.serial = randomAlphanumeric(random, 12);
        return profile;
    }

    private static String randomHex(SecureRandom random, int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(Character.forDigit(random.nextInt(16), 16));
        }
        return sb.toString();
    }

    private static String randomDigits(SecureRandom random, int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append((char) ('0' + random.nextInt(10)));
        }
        return sb.toString();
    }

    private static String randomAlphanumeric(SecureRandom random, int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /** TAC (8) + serial (6) + Luhn check digit = 15-digit IMEI. */
    private static String makeImei(SecureRandom random, String tac) {
        String body = tac + randomDigits(random, 6);
        return body + luhnCheckDigit(body);
    }

    /** 89 (telecom) + 86 (China) + issuer + account + Luhn check = 20-digit ICCID. */
    private static String makeIccid(SecureRandom random, String operatorNumeric) {
        String issuer;
        if ("46001".equals(operatorNumeric)) {
            issuer = "01";
        } else if ("46011".equals(operatorNumeric)) {
            issuer = "11";
        } else {
            issuer = "00";
        }
        String body = "8986" + issuer + randomDigits(random, 13);
        return body + luhnCheckDigit(body);
    }

    private static int luhnCheckDigit(String body) {
        int sum = 0;
        boolean doubleDigit = true;
        for (int i = body.length() - 1; i >= 0; i--) {
            int digit = body.charAt(i) - '0';
            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return (10 - (sum % 10)) % 10;
    }

    /** Locally administered unicast MAC, like a randomized Wi-Fi MAC. */
    private static String makeMac(SecureRandom random) {
        int[] firstOctets = {0x02, 0x06, 0x0A, 0x0E};
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%02x", firstOctets[random.nextInt(firstOctets.length)]));
        for (int i = 0; i < 5; i++) {
            sb.append(String.format(":%02x", random.nextInt(256)));
        }
        return sb.toString();
    }

    /** BSSID companion for the Wi-Fi MAC (same station, different radio). */
    public String bssid() {
        if (macAddress == null || macAddress.length() < 2) {
            return macAddress;
        }
        int first = Integer.parseInt(macAddress.substring(0, 2), 16);
        return String.format("%02x", first ^ 0x02) + macAddress.substring(2);
    }

    public String displayModel() {
        return manufacturer + " " + model;
    }

    /** System properties guest native code should see for this profile. */
    public Map<String, String> systemProperties() {
        Map<String, String> props = new LinkedHashMap<>();
        props.put("ro.product.brand", brand);
        props.put("ro.product.manufacturer", manufacturer);
        props.put("ro.product.model", model);
        props.put("ro.product.device", device);
        props.put("ro.product.name", product);
        props.put("ro.product.board", board);
        props.put("ro.hardware", hardware);
        props.put("ro.boot.hardware", hardware);
        props.put("ro.build.fingerprint", fingerprint);
        props.put("ro.build.id", buildId);
        props.put("ro.build.display.id", display);
        props.put("ro.build.version.release", release);
        props.put("ro.build.version.sdk", String.valueOf(sdk));
        props.put("ro.build.version.security_patch", securityPatch);
        props.put("ro.serialno", serial);
        props.put("ro.boot.serialno", serial);
        // Partition-scoped variants apps commonly read directly
        for (String partition : new String[]{"system", "vendor", "odm", "product"}) {
            props.put("ro.product." + partition + ".brand", brand);
            props.put("ro.product." + partition + ".manufacturer", manufacturer);
            props.put("ro.product." + partition + ".model", model);
            props.put("ro.product." + partition + ".device", device);
            props.put("ro.product." + partition + ".name", product);
            props.put("ro." + partition + ".build.fingerprint", fingerprint);
        }
        props.put("ro.build.type", "user");
        props.put("ro.build.tags", "release-keys");
        props.put("ro.kernel.qemu", "0");
        props.put("ro.boot.qemu", "0");
        return props;
    }

    public Properties toProperties() {
        Properties p = new Properties();
        p.setProperty("brand", brand);
        p.setProperty("manufacturer", manufacturer);
        p.setProperty("model", model);
        p.setProperty("device", device);
        p.setProperty("product", product);
        p.setProperty("board", board);
        p.setProperty("hardware", hardware);
        p.setProperty("fingerprint", fingerprint);
        p.setProperty("buildId", buildId);
        p.setProperty("display", display);
        p.setProperty("release", release);
        p.setProperty("sdk", String.valueOf(sdk));
        p.setProperty("securityPatch", securityPatch);
        p.setProperty("tac", tac);
        p.setProperty("androidId", androidId);
        p.setProperty("imei", imei);
        p.setProperty("imei2", imei2);
        p.setProperty("imsi", imsi);
        p.setProperty("iccid", iccid);
        p.setProperty("simSerial", simSerial);
        p.setProperty("macAddress", macAddress);
        p.setProperty("serial", serial);
        p.setProperty("operatorNumeric", operatorNumeric);
        p.setProperty("operatorName", operatorName);
        return p;
    }

    public static DeviceProfile fromProperties(Properties p) {
        String[] required = {"brand", "model", "device", "fingerprint", "androidId", "imei", "imsi", "macAddress"};
        for (String key : required) {
            String value = p.getProperty(key);
            if (value == null || value.isEmpty()) {
                return null;
            }
        }
        DeviceProfile profile = new DeviceProfile();
        profile.brand = p.getProperty("brand");
        profile.manufacturer = p.getProperty("manufacturer", profile.brand);
        profile.model = p.getProperty("model");
        profile.device = p.getProperty("device");
        profile.product = p.getProperty("product", profile.device);
        profile.board = p.getProperty("board", "");
        profile.hardware = p.getProperty("hardware", "qcom");
        profile.fingerprint = p.getProperty("fingerprint");
        profile.buildId = p.getProperty("buildId", "");
        profile.display = p.getProperty("display", profile.buildId);
        profile.release = p.getProperty("release", "14");
        try {
            profile.sdk = Integer.parseInt(p.getProperty("sdk", "34"));
        } catch (NumberFormatException e) {
            profile.sdk = 34;
        }
        profile.securityPatch = p.getProperty("securityPatch", "");
        profile.tac = p.getProperty("tac", "");
        profile.androidId = p.getProperty("androidId");
        profile.imei = p.getProperty("imei");
        profile.imei2 = p.getProperty("imei2", profile.imei);
        profile.imsi = p.getProperty("imsi");
        profile.iccid = p.getProperty("iccid", "");
        profile.simSerial = p.getProperty("simSerial", profile.iccid);
        profile.macAddress = p.getProperty("macAddress");
        profile.serial = p.getProperty("serial", "");
        profile.operatorNumeric = p.getProperty("operatorNumeric", "46000");
        profile.operatorName = p.getProperty("operatorName", "");
        return profile;
    }
}
