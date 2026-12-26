package com.vishalsyntax.nettools;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java IPv4 subnet calculations. No Android dependencies, so this class
 * can be unit-tested on a plain JVM (see test/.../SubnetMathTest.java).
 *
 * Addresses are held in a long (0..4294967295) to avoid signed-int pain.
 */
public final class SubnetMath {

    private SubnetMath() {}

    public static final class Info {
        public final long ip;
        public final int prefix;
        public final long mask;
        public final long wildcard;
        public final long network;
        public final long broadcast;
        public final long firstUsable;
        public final long lastUsable;
        public final long totalAddresses;
        public final long usableHosts;

        Info(long ip, int prefix) {
            this.ip = ip;
            this.prefix = prefix;
            this.mask = maskFor(prefix);
            this.wildcard = (~mask) & 0xFFFFFFFFL;
            this.network = ip & mask;
            this.broadcast = network | wildcard;
            this.totalAddresses = 1L << (32 - prefix);
            if (prefix == 32) {
                // Single host route.
                this.usableHosts = 1;
                this.firstUsable = ip;
                this.lastUsable = ip;
            } else if (prefix == 31) {
                // RFC 3021 point-to-point link: both addresses are usable.
                this.usableHosts = 2;
                this.firstUsable = network;
                this.lastUsable = broadcast;
            } else {
                this.usableHosts = totalAddresses - 2;
                this.firstUsable = network + 1;
                this.lastUsable = broadcast - 1;
            }
        }
    }

    public static Info calculate(long ip, int prefix) {
        if (prefix < 0 || prefix > 32) {
            throw new IllegalArgumentException("Prefix must be between 0 and 32");
        }
        return new Info(ip, prefix);
    }

    public static long maskFor(int prefix) {
        if (prefix < 0 || prefix > 32) {
            throw new IllegalArgumentException("Prefix must be between 0 and 32");
        }
        if (prefix == 0) return 0L;
        return (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
    }

    /** Parses "a.b.c.d" into a long. Throws IllegalArgumentException if invalid. */
    public static long parseIp(String text) {
        if (text == null) throw new IllegalArgumentException("IP address is empty");
        String s = text.trim();
        String[] parts = s.split("\\.", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Enter an IPv4 address like 192.168.1.10");
        }
        long value = 0;
        for (String part : parts) {
            if (part.isEmpty() || part.length() > 3) {
                throw new IllegalArgumentException("Invalid octet: \"" + part + "\"");
            }
            for (int i = 0; i < part.length(); i++) {
                if (!Character.isDigit(part.charAt(i))) {
                    throw new IllegalArgumentException("Invalid octet: \"" + part + "\"");
                }
            }
            int octet = Integer.parseInt(part);
            if (octet > 255) {
                throw new IllegalArgumentException("Octet out of range (0-255): " + octet);
            }
            value = (value << 8) | octet;
        }
        return value;
    }

    public static boolean isValidIp(String text) {
        try {
            parseIp(text);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static String toIp(long value) {
        return ((value >>> 24) & 0xFF) + "." + ((value >>> 16) & 0xFF) + "."
                + ((value >>> 8) & 0xFF) + "." + (value & 0xFF);
    }

    /** "11000000.10101000.00000001.00001010" */
    public static String toBinary(long value) {
        StringBuilder sb = new StringBuilder(35);
        for (int octet = 3; octet >= 0; octet--) {
            long b = (value >>> (octet * 8)) & 0xFF;
            for (int bit = 7; bit >= 0; bit--) {
                sb.append(((b >>> bit) & 1) == 1 ? '1' : '0');
            }
            if (octet > 0) sb.append('.');
        }
        return sb.toString();
    }

    /** Classic classful class: A, B, C, D (multicast) or E (experimental). */
    public static String ipClass(long ip) {
        long first = (ip >>> 24) & 0xFF;
        if (first < 128) return "A";
        if (first < 192) return "B";
        if (first < 224) return "C";
        if (first < 240) return "D (multicast)";
        return "E (experimental)";
    }

    /** RFC 1918 private ranges only. */
    public static boolean isPrivate(long ip) {
        long a = (ip >>> 24) & 0xFF;
        long b = (ip >>> 16) & 0xFF;
        if (a == 10) return true;
        if (a == 172 && b >= 16 && b <= 31) return true;
        if (a == 192 && b == 168) return true;
        return false;
    }

    /** Human label: Private, Public, Loopback, Link-local, CGNAT, Multicast... */
    public static String addressType(long ip) {
        long a = (ip >>> 24) & 0xFF;
        long b = (ip >>> 16) & 0xFF;
        if (isPrivate(ip)) return "Private (RFC 1918)";
        if (a == 127) return "Loopback";
        if (a == 169 && b == 254) return "Link-local (APIPA)";
        if (a == 100 && b >= 64 && b <= 127) return "CGNAT shared address space (RFC 6598)";
        if (a >= 224 && a < 240) return "Multicast";
        if (a == 0) return "Unspecified / software";
        if (ip == 0xFFFFFFFFL) return "Limited broadcast";
        return "Public";
    }

    /**
     * Splits a base network into equal subnets of the given new prefix.
     * Returns each subnet's Info. Caller should cap newPrefix - prefix so the
     * list does not explode (this method refuses more than 65536 subnets).
     */
    public static List<Info> split(long baseIp, int basePrefix, int newPrefix) {
        if (newPrefix < basePrefix) {
            throw new IllegalArgumentException(
                    "New prefix /" + newPrefix + " is shorter than base /" + basePrefix);
        }
        if (newPrefix > 32) {
            throw new IllegalArgumentException("Prefix must be between 0 and 32");
        }
        int borrowed = newPrefix - basePrefix;
        if (borrowed > 16) {
            throw new IllegalArgumentException("That would create over 65,536 subnets — too many to list");
        }
        Info base = calculate(baseIp, basePrefix);
        long step = 1L << (32 - newPrefix);
        int count = 1 << borrowed;
        List<Info> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(calculate(base.network + i * step, newPrefix));
        }
        return out;
    }

    /** Smallest new prefix that yields at least {@code wanted} subnets. */
    public static int prefixForSubnetCount(int basePrefix, int wanted) {
        if (wanted < 1) throw new IllegalArgumentException("Subnet count must be at least 1");
        int bits = 0;
        while ((1 << bits) < wanted) bits++;
        int newPrefix = basePrefix + bits;
        if (newPrefix > 32) {
            throw new IllegalArgumentException(
                    "Cannot fit " + wanted + " subnets inside a /" + basePrefix);
        }
        return newPrefix;
    }

    public static String formatCount(long n) {
        return String.format("%,d", n);
    }
}
