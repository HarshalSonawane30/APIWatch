package com.apiwatch.security;

import org.springframework.stereotype.Service;

import java.net.Inet6Address;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.Set;

@Service
public class UrlSecurityService {

    private static final Set<String> BLOCKED_HOSTS = Set.of(
            "localhost",
            "metadata.google.internal",
            "metadata"
    );

    public void validateUrl(String url) {
        final URI uri;
        try {
            uri = URI.create(url);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Invalid API URL");
        }

        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http")
                || scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException(
                    "Only HTTP and HTTPS URLs are allowed"
            );
        }

        if (uri.getRawUserInfo() != null) {
            throw new IllegalArgumentException("URL credentials are not allowed");
        }

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Invalid API hostname");
        }
        host = host.toLowerCase(Locale.ROOT);
        if (host.startsWith("[") && host.endsWith("]")) {
            host = host.substring(1, host.length() - 1);
        }

        String normalizedHost = host.endsWith(".")
                ? host.substring(0, host.length() - 1)
                : host;
        if (BLOCKED_HOSTS.contains(normalizedHost)
                || normalizedHost.endsWith(".localhost")
                || normalizedHost.endsWith(".local")) {
            throw new IllegalArgumentException("This hostname is not allowed");
        }

        int port = uri.getPort();
        if (port != -1 && port != 80 && port != 443) {
            throw new IllegalArgumentException("This port is not allowed");
        }

        try {
            for (InetAddress address : InetAddress.getAllByName(host)) {
                if (isPrivateOrLocal(address)) {
                    throw new IllegalArgumentException(
                            "Private or local network addresses are not allowed"
                    );
                }
            }
        } catch (UnknownHostException exception) {
            throw new IllegalArgumentException("Unable to resolve API hostname");
        }
    }

    private boolean isPrivateOrLocal(InetAddress address) {
        if (address.isAnyLocalAddress()
                || address.isLoopbackAddress()
                || address.isLinkLocalAddress()
                || address.isSiteLocalAddress()
                || address.isMulticastAddress()) {
            return true;
        }

        if (address instanceof Inet4Address) {
            byte[] bytes = address.getAddress();
            int first = Byte.toUnsignedInt(bytes[0]);
            int second = Byte.toUnsignedInt(bytes[1]);
            int third = Byte.toUnsignedInt(bytes[2]);

            // Non-global-use ranges not consistently covered by InetAddress helpers:
            // 0/8, CGNAT 100.64/10, documentation, benchmarking and reserved space.
            return first == 0
                    || (first == 100 && second >= 64 && second <= 127)
                    || (first == 192 && second == 0 && third == 0)
                    || (first == 192 && second == 0 && third == 2)
                    || (first == 192 && second == 88 && third == 99)
                    || (first == 198 && (second == 18 || second == 19
                            || (second == 51 && third == 100)))
                    || (first == 203 && second == 0 && third == 113)
                    || first >= 240;
        }

        if (address instanceof Inet6Address) {
            byte[] bytes = address.getAddress();
            // IPv6 unique-local addresses (fc00::/7), including cloud metadata ranges.
            // Also reject documentation and transition ranges to avoid tunneled private IPv4.
            return (bytes[0] & 0xfe) == 0xfc
                    || (Byte.toUnsignedInt(bytes[0]) == 0x20
                            && Byte.toUnsignedInt(bytes[1]) == 0x01
                            && (Byte.toUnsignedInt(bytes[2]) == 0x0d
                                    && Byte.toUnsignedInt(bytes[3]) == 0xb8))
                    || (Byte.toUnsignedInt(bytes[0]) == 0x20
                            && Byte.toUnsignedInt(bytes[1]) == 0x02);
        }

        return false;
    }
}
