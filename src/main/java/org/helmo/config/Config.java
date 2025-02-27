package org.helmo.config;

import java.util.List;

public record Config(
        String multicastAddress,
        int multicastPort,
        int unicastPort,
        String networkInterface,
        boolean tls,
        String workingFolderPath,
        List<User> users
) {
}
