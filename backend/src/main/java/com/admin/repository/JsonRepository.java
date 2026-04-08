package com.admin.repository;

import com.admin.exception.DataAccessException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * JSON文件数据仓库
 * 提供线程安全的JSON文件读写操作，带内存缓存
 */
@Slf4j
@Repository
public class JsonRepository {

    @Value("${app.data.path:./data}")
    private String dataPath;

    private final ObjectMapper objectMapper;
    
    /**
     * 文件级别的读写锁，确保并发安全
     * 每个文件有独立的锁，不同文件可以并发操作
     */
    private final Map<String, ReadWriteLock> fileLocks = new ConcurrentHashMap<>();
    
    /**
     * 内存缓存，避免频繁读取文件
     * key: filename, value: CacheEntry
     */
    private final Map<String, CacheEntry<?>> cache = new ConcurrentHashMap<>();
    
    /**
     * 缓存条目，包含数据和文件最后修改时间
     */
    private static class CacheEntry<T> {
        final List<T> data;
        final long lastModified;
        
        CacheEntry(List<T> data, long lastModified) {
            this.data = data;
            this.lastModified = lastModified;
        }
    }

    public JsonRepository() {
        this.objectMapper = new ObjectMapper();
        
        // 配置日期时间格式 - 支持 ISO 格式 yyyy-MM-dd'T'HH:mm:ss
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        // 使用 ISO_LOCAL_DATE_TIME 格式，它能正确解析 2024-01-01T09:00:00
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(formatter));
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formatter));
        
        this.objectMapper.registerModule(javaTimeModule);
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @PostConstruct
    public void init() {
        try {
            Path path = Paths.get(dataPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("创建数据目录: {}", path.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("创建数据目录失败", e);
            throw new DataAccessException("创建数据目录失败", dataPath, e);
        }
    }

    /**
     * 获取文件对应的读写锁
     */
    private ReadWriteLock getLock(String filename) {
        return fileLocks.computeIfAbsent(filename, k -> new ReentrantReadWriteLock());
    }

    /**
     * 读取JSON文件为列表（带缓存）
     * @param filename 文件名
     * @param typeRef 类型引用
     * @return 数据列表
     * @throws DataAccessException 当发生IO错误时抛出
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> readList(String filename, TypeReference<List<T>> typeRef) {
        ReadWriteLock lock = getLock(filename);
        lock.readLock().lock();
        try {
            File file = new File(dataPath, filename);
            if (!file.exists()) {
                log.debug("文件不存在，返回空列表: {}", filename);
                return new ArrayList<>();
            }
            
            // 检查缓存是否有效
            long currentModified = file.lastModified();
            CacheEntry<?> entry = cache.get(filename);
            if (entry != null && entry.lastModified == currentModified) {
                log.debug("从缓存读取: {}, 记录数: {}", filename, entry.data.size());
                return new ArrayList<>((List<T>) entry.data);
            }
            
            // 缓存失效或不存在，从文件读取
            List<T> result = objectMapper.readValue(file, typeRef);
            cache.put(filename, new CacheEntry<>(new ArrayList<>(result), currentModified));
            log.debug("从文件读取并缓存: {}, 记录数: {}", filename, result.size());
            return result;
        } catch (IOException e) {
            log.error("读取JSON文件失败: {}", filename, e);
            throw new DataAccessException("读取数据文件失败: " + filename, filename, e);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 将列表写入JSON文件（同时更新缓存）
     * @param filename 文件名
     * @param data 数据列表
     * @throws DataAccessException 当发生IO错误时抛出
     */
    public <T> void writeList(String filename, List<T> data) {
        ReadWriteLock lock = getLock(filename);
        lock.writeLock().lock();
        try {
            File file = new File(dataPath, filename);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, data);
            
            // 更新缓存
            cache.put(filename, new CacheEntry<>(new ArrayList<>(data), file.lastModified()));
            log.debug("写入JSON文件并更新缓存: {}, 记录数: {}", filename, data.size());
        } catch (IOException e) {
            log.error("写入JSON文件失败: {}", filename, e);
            throw new DataAccessException("保存数据文件失败: " + filename, filename, e);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 原子性地执行读取-修改-保存操作
     * 解决并发环境下的数据竞争问题
     * @param filename 文件名
     * @param typeRef 类型引用
     * @param modifier 修改函数，接收当前数据列表，返回修改后的列表
     * @return 修改后的数据列表
     */
    public <T> List<T> atomicUpdate(String filename, TypeReference<List<T>> typeRef, 
                                     java.util.function.Function<List<T>, List<T>> modifier) {
        ReadWriteLock lock = getLock(filename);
        lock.writeLock().lock();
        try {
            // 在写锁保护下读取
            File file = new File(dataPath, filename);
            List<T> data;
            if (!file.exists()) {
                data = new ArrayList<>();
            } else {
                data = objectMapper.readValue(file, typeRef);
            }
            
            // 执行修改
            List<T> modifiedData = modifier.apply(data);
            
            // 写回文件
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, modifiedData);
            
            // 更新缓存
            cache.put(filename, new CacheEntry<>(new ArrayList<>(modifiedData), file.lastModified()));
            log.debug("原子更新文件: {}, 记录数: {}", filename, modifiedData.size());
            
            return modifiedData;
        } catch (IOException e) {
            log.error("原子更新JSON文件失败: {}", filename, e);
            throw new DataAccessException("原子更新数据文件失败: " + filename, filename, e);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 清除指定文件的缓存
     */
    public void clearCache(String filename) {
        cache.remove(filename);
        log.debug("清除缓存: {}", filename);
    }
    
    /**
     * 清除所有缓存
     */
    public void clearAllCache() {
        cache.clear();
        log.debug("清除所有缓存");
    }
}
