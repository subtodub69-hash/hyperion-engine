package dev.hyperion.client.net;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.regex.Pattern;

public final class FastIpResolver {
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$"
    );

    private FastIpResolver() {}

    public static boolean isLiteralIp(String host) {
        if (host == null || host.isEmpty()) return false;
        String clean = host.startsWith("[") && host.endsWith("]")
                ? host.substring(1, host.length() - 1) : host;
        if (IPV4_PATTERN.matcher(clean).matches()) return true;
        return clean.indexOf(':') >= 0 && !clean.contains(" ");
    }

    public static InetSocketAddress resolveFast(String host, int port) throws UnknownHostException {
        if (isLiteralIp(host)) {
            InetAddress numeric = InetAddress.getByName(host);
            return new InetSocketAddress(InetAddress.getByAddress(host, numeric.getAddress()), port);
        }
        return new InetSocketAddress(host, port);
    }
}