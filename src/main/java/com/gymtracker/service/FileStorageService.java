package com.gymtracker.service;

import java.io.InputStream;

public interface FileStorageService {

    String upload(String fileName, InputStream inputStream, long contentLength, String contentType);

    InputStream download(String fileKey);

    void delete(String fileKey);

    String getFileUrl(String fileKey);
}
