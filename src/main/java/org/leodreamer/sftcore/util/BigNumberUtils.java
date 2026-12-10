package org.leodreamer.sftcore.util;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BigNumberUtils {

    public static final BigInteger LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);

    public static final BigInteger LONG_MIN = BigInteger.valueOf(Long.MIN_VALUE);

    public static final BigInteger INT_MAX = BigInteger.valueOf(Integer.MAX_VALUE);

    public static final BigInteger INT_MIN = BigInteger.valueOf(Integer.MIN_VALUE);

    private BigNumberUtils() {}

    public static long getLongValue(BigInteger value) {
        return value.compareTo(LONG_MAX) > 0 ? Long.MAX_VALUE :
            value.compareTo(LONG_MIN) < 0 ? Long.MIN_VALUE : value.longValue();
    }

    public static int getIntValue(BigInteger value) {
        return value.compareTo(INT_MAX) > 0 ? Integer.MAX_VALUE :
            value.compareTo(INT_MIN) < 0 ? Integer.MIN_VALUE : value.intValue();
    }

    public static String getStringValue(BigInteger value) {
        return value.signum() > 0 ? value.toString(16) : "0";
    }

    public static BigInteger getBigIntegerValue(String value) {
        return new BigInteger(value, 16);
    }

    public static BigDecimal getBigDecimalValue(String value) {
        return new BigDecimal(getBigIntegerValue(value));
    }
}
