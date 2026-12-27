package com.vishalsyntax.nettools;

import java.util.List;

/**
 * Plain-JVM tests for SubnetMath (no JUnit needed):
 *   javac -d /tmp/classes src/com/vishalsyntax/nettools/SubnetMath.java \
 *         test/com/vishalsyntax/nettools/SubnetMathTest.java
 *   java -cp /tmp/classes com.vishalsyntax.nettools.SubnetMathTest
 */
public final class SubnetMathTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void eq(String name, Object expected, Object actual) {
        if (expected.equals(actual)) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
        }
    }

    private static void expectThrow(String name, Runnable r) {
        try {
            r.run();
            failed++;
            System.out.println("FAIL " + name + " expected exception, none thrown");
        } catch (IllegalArgumentException e) {
            passed++;
            System.out.println("PASS " + name + " (" + e.getMessage() + ")");
        }
    }

    public static void main(String[] args) {
        // 192.168.1.10/24
        SubnetMath.Info a = SubnetMath.calculate(SubnetMath.parseIp("192.168.1.10"), 24);
        eq("/24 network", "192.168.1.0", SubnetMath.toIp(a.network));
        eq("/24 broadcast", "192.168.1.255", SubnetMath.toIp(a.broadcast));
        eq("/24 mask", "255.255.255.0", SubnetMath.toIp(a.mask));
        eq("/24 wildcard", "0.0.0.255", SubnetMath.toIp(a.wildcard));
        eq("/24 first usable", "192.168.1.1", SubnetMath.toIp(a.firstUsable));
        eq("/24 last usable", "192.168.1.254", SubnetMath.toIp(a.lastUsable));
        eq("/24 total", 256L, a.totalAddresses);
        eq("/24 usable", 254L, a.usableHosts);
        eq("192.168 class", "C", SubnetMath.ipClass(a.ip));
        eq("192.168 private", true, SubnetMath.isPrivate(a.ip));
        eq("binary", "11000000.10101000.00000001.00001010", SubnetMath.toBinary(a.ip));

        // 10.0.0.0/8
        SubnetMath.Info b = SubnetMath.calculate(SubnetMath.parseIp("10.0.0.0"), 8);
        eq("/8 network", "10.0.0.0", SubnetMath.toIp(b.network));
        eq("/8 broadcast", "10.255.255.255", SubnetMath.toIp(b.broadcast));
        eq("/8 mask", "255.0.0.0", SubnetMath.toIp(b.mask));
        eq("/8 usable", 16777214L, b.usableHosts);
        eq("10 class", "A", SubnetMath.ipClass(b.ip));
        eq("10 private", true, SubnetMath.isPrivate(b.ip));

        // 172.16.5.4/26
        SubnetMath.Info c = SubnetMath.calculate(SubnetMath.parseIp("172.16.5.4"), 26);
        eq("/26 network", "172.16.5.0", SubnetMath.toIp(c.network));
        eq("/26 broadcast", "172.16.5.63", SubnetMath.toIp(c.broadcast));
        eq("/26 mask", "255.255.255.192", SubnetMath.toIp(c.mask));
        eq("/26 first usable", "172.16.5.1", SubnetMath.toIp(c.firstUsable));
        eq("/26 last usable", "172.16.5.62", SubnetMath.toIp(c.lastUsable));
        eq("/26 usable", 62L, c.usableHosts);
        eq("172.16 class", "B", SubnetMath.ipClass(c.ip));
        eq("172.16 private", true, SubnetMath.isPrivate(c.ip));
        eq("172.32 not private", false, SubnetMath.isPrivate(SubnetMath.parseIp("172.32.0.1")));

        // Public address
        eq("8.8.8.8 public", false, SubnetMath.isPrivate(SubnetMath.parseIp("8.8.8.8")));
        eq("8.8.8.8 type", "Public", SubnetMath.addressType(SubnetMath.parseIp("8.8.8.8")));
        eq("127.0.0.1 type", "Loopback", SubnetMath.addressType(SubnetMath.parseIp("127.0.0.1")));
        eq("169.254 type", "Link-local (APIPA)",
                SubnetMath.addressType(SubnetMath.parseIp("169.254.1.1")));
        eq("224 class", "D (multicast)", SubnetMath.ipClass(SubnetMath.parseIp("224.0.0.1")));

        // /31 RFC 3021
        SubnetMath.Info d = SubnetMath.calculate(SubnetMath.parseIp("192.168.1.0"), 31);
        eq("/31 total", 2L, d.totalAddresses);
        eq("/31 usable", 2L, d.usableHosts);
        eq("/31 first", "192.168.1.0", SubnetMath.toIp(d.firstUsable));
        eq("/31 last", "192.168.1.1", SubnetMath.toIp(d.lastUsable));
        eq("/31 mask", "255.255.255.254", SubnetMath.toIp(d.mask));

        // /32 host route
        SubnetMath.Info e = SubnetMath.calculate(SubnetMath.parseIp("203.0.113.7"), 32);
        eq("/32 total", 1L, e.totalAddresses);
        eq("/32 usable", 1L, e.usableHosts);
        eq("/32 network==ip", "203.0.113.7", SubnetMath.toIp(e.network));
        eq("/32 broadcast==ip", "203.0.113.7", SubnetMath.toIp(e.broadcast));
        eq("/32 mask", "255.255.255.255", SubnetMath.toIp(e.mask));
        eq("/32 wildcard", "0.0.0.0", SubnetMath.toIp(e.wildcard));

        // /0 and /30
        SubnetMath.Info f = SubnetMath.calculate(SubnetMath.parseIp("1.2.3.4"), 0);
        eq("/0 mask", "0.0.0.0", SubnetMath.toIp(f.mask));
        eq("/0 network", "0.0.0.0", SubnetMath.toIp(f.network));
        eq("/0 broadcast", "255.255.255.255", SubnetMath.toIp(f.broadcast));
        eq("/0 total", 4294967296L, f.totalAddresses);
        SubnetMath.Info g = SubnetMath.calculate(SubnetMath.parseIp("192.168.1.5"), 30);
        eq("/30 network", "192.168.1.4", SubnetMath.toIp(g.network));
        eq("/30 broadcast", "192.168.1.7", SubnetMath.toIp(g.broadcast));
        eq("/30 usable", 2L, g.usableHosts);

        // Splitter: 192.168.1.0/24 into 4 x /26
        List<SubnetMath.Info> parts = SubnetMath.split(SubnetMath.parseIp("192.168.1.0"), 24, 26);
        eq("split count", 4, parts.size());
        eq("split[0]", "192.168.1.0", SubnetMath.toIp(parts.get(0).network));
        eq("split[1]", "192.168.1.64", SubnetMath.toIp(parts.get(1).network));
        eq("split[2]", "192.168.1.128", SubnetMath.toIp(parts.get(2).network));
        eq("split[3] broadcast", "192.168.1.255", SubnetMath.toIp(parts.get(3).broadcast));
        eq("prefix for 4 subnets of /24", 26, SubnetMath.prefixForSubnetCount(24, 4));
        eq("prefix for 5 subnets of /24", 27, SubnetMath.prefixForSubnetCount(24, 5));
        eq("prefix for 1 subnet of /24", 24, SubnetMath.prefixForSubnetCount(24, 1));

        // Parsing / validation
        eq("parse roundtrip", "255.255.255.255",
                SubnetMath.toIp(SubnetMath.parseIp("255.255.255.255")));
        expectThrow("reject 999 octet", () -> SubnetMath.parseIp("999.1.1.1"));
        expectThrow("reject 3 octets", () -> SubnetMath.parseIp("192.168.1"));
        expectThrow("reject letters", () -> SubnetMath.parseIp("a.b.c.d"));
        expectThrow("reject empty", () -> SubnetMath.parseIp(""));
        expectThrow("reject prefix 33", () -> SubnetMath.calculate(0, 33));
        expectThrow("reject split shorter", () ->
                SubnetMath.split(SubnetMath.parseIp("10.0.0.0"), 24, 16));
        expectThrow("reject too many subnets", () ->
                SubnetMath.split(SubnetMath.parseIp("10.0.0.0"), 8, 32));

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
