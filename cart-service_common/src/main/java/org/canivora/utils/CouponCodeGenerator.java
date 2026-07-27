package org.canivora.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class CouponCodeGenerator {
    private static final String ALPHA_NUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String NUMERIC = "0123456789";
    private static final String ALPHABETIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final Random RANDOM = new Random();

    public static List<String> generateCouponCodes(int couponQuantity, int couponLength, String codeFormat, String codePrefix, String codeSuffix) {
        List<String> couponCodes = new ArrayList<>();

        String characterSet;
        if ("NUMERIC".equalsIgnoreCase(codeFormat)) {
            characterSet = NUMERIC;
        } else if ("ALPHABETIC".equalsIgnoreCase(codeFormat)) {
            characterSet = ALPHABETIC;
        } else {
            characterSet = ALPHA_NUMERIC; // Default to alphanumeric
        }

        for (int i = 0; i < couponQuantity; i++) {
            String generatedCode = generateRandomString(couponLength, characterSet);
            String finalCode = (codePrefix != null ? codePrefix : "") + generatedCode + (codeSuffix != null ? codeSuffix : "");
            couponCodes.add(finalCode);
        }

        return couponCodes;
    }

    private static String generateRandomString(int length, String characterSet) {
        return IntStream.range(0, length)
                .mapToObj(i -> String.valueOf(characterSet.charAt(RANDOM.nextInt(characterSet.length()))))
                .collect(Collectors.joining());
    }

}
