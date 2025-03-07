package org.helmo.service;

import org.helmo.protocol.Protocols;

public class ServiceProvider {
    private final ConfigService configService;
    private final AuthService authService;
    private final FileService fileService;
    private Protocols protocols;

    public ServiceProvider(ConfigService configService, AuthService authService, FileService fileService) {
        this.configService = configService;
        this.authService = authService;
        this.fileService = fileService;
    }
    public Protocols getProtocols() {
        return protocols;
    }

    public void setProtocols(Protocols protocols) {
        this.protocols = protocols;
    }

    public ConfigService getConfigService() {
        return configService;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public FileService getFileService() {
        return fileService;
    }
}
