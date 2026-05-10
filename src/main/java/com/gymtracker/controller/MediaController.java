package com.gymtracker.controller;

import com.gymtracker.common.Result;
import com.gymtracker.mapper.MediaAttachmentMapper;
import com.gymtracker.model.entity.MediaAttachment;
import com.gymtracker.service.FileStorageService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    private final FileStorageService fileStorageService;
    private final MediaAttachmentMapper mediaAttachmentMapper;

    public MediaController(FileStorageService fileStorageService, MediaAttachmentMapper mediaAttachmentMapper) {
        this.fileStorageService = fileStorageService;
        this.mediaAttachmentMapper = mediaAttachmentMapper;
    }

    @PostMapping("/upload")
    public Result<MediaAttachment> upload(@RequestParam("file") MultipartFile file,
                                          Authentication authentication) throws IOException {
        Long userId = Long.valueOf(authentication.getName());

        String fileKey = fileStorageService.upload(
                file.getOriginalFilename(),
                file.getInputStream(),
                file.getSize(),
                file.getContentType()
        );

        MediaAttachment media = new MediaAttachment();
        media.setUserId(userId);
        media.setFileName(file.getOriginalFilename());
        media.setFileKey(fileKey);
        media.setFileSize(file.getSize());
        media.setContentType(file.getContentType());
        mediaAttachmentMapper.insert(media);

        return Result.success(media);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        MediaAttachment media = mediaAttachmentMapper.selectById(id);
        if (media != null) {
            fileStorageService.delete(media.getFileKey());
            mediaAttachmentMapper.deleteById(id);
        }
        return Result.success();
    }
}
