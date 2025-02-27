package org.helmo.config;

import java.util.List;

public record User(
        String login,
        String hashpass,
        String aesKey,
        List<String> files
) {
}
