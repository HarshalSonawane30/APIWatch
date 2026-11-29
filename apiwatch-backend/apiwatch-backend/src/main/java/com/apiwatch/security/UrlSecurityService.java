package com.apiwatch.security;

import org.springframework.stereotype.Service;

import java.net.Inet6Address;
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

        if (address instanceof Inet6Address) {
            byte[] bytes = address.getAddress();
            // IPv6 unique-local addresses (fc00::/7), including cloud metadata ranges.
            return (bytes[0] & 0xfe) == 0xfc;
        }

        return false;
    }
}
