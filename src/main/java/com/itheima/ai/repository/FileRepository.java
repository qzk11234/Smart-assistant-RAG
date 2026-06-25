package com.itheima.ai.repository;

import org.springframework.core.io.Resource;

public interface FileRepository {
    /**
     * 保存文件
     * @param chatId 聊天ID
     * @param resource 文件资源
     * @return 是否保存成功
     */
    boolean save(String chatId, Resource resource);

    /**
     * 获取文件
     * @param chatId 聊天ID
     * @return 文件资源
     */
    Resource getFile(String chatId);
}
