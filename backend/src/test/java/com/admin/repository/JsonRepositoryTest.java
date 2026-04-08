package com.admin.repository;

import com.admin.exception.DataAccessException;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JSON仓库测试")
class JsonRepositoryTest {

    @TempDir
    Path tempDir;

    private JsonRepository jsonRepository;

    @BeforeEach
    void setUp() {
        jsonRepository = new JsonRepository();
        ReflectionTestUtils.setField(jsonRepository, "dataPath", tempDir.toString());
    }

    @Test
    @DisplayName("读取列表 - 文件不存在返回空列表")
    void readList_FileNotExists() {
        List<TestEntity> result = jsonRepository.readList("nonexistent.json", new TypeReference<>() {});
        
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("写入和读取列表 - 成功")
    void writeAndReadList_Success() {
        List<TestEntity> data = new ArrayList<>();
        data.add(new TestEntity("1", "测试数据1"));
        data.add(new TestEntity("2", "测试数据2"));
        
        jsonRepository.writeList("test.json", data);
        List<TestEntity> result = jsonRepository.readList("test.json", new TypeReference<>() {});
        
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo("1");
        assertThat(result.get(0).getName()).isEqualTo("测试数据1");
    }

    @Test
    @DisplayName("写入列表 - 覆盖已有文件")
    void writeList_OverwriteExisting() {
        List<TestEntity> data1 = new ArrayList<>();
        data1.add(new TestEntity("1", "原始数据"));
        jsonRepository.writeList("test.json", data1);
        
        List<TestEntity> data2 = new ArrayList<>();
        data2.add(new TestEntity("2", "新数据"));
        jsonRepository.writeList("test.json", data2);
        
        List<TestEntity> result = jsonRepository.readList("test.json", new TypeReference<>() {});
        
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo("2");
    }

    @Test
    @DisplayName("并发写入测试 - 线程安全")
    void concurrentWrite_ThreadSafe() throws InterruptedException {
        int threadCount = 10;
        int operationsPerThread = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        List<TestEntity> data = new ArrayList<>();
                        data.add(new TestEntity(threadId + "-" + j, "线程" + threadId + "数据" + j));
                        jsonRepository.writeList("concurrent.json", data);
                        successCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        
        // 所有操作都应该成功完成
        assertThat(successCount.get()).isEqualTo(threadCount * operationsPerThread);
        
        // 文件应该存在且可读
        List<TestEntity> result = jsonRepository.readList("concurrent.json", new TypeReference<>() {});
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("并发读写测试 - 读写锁")
    void concurrentReadWrite_ReadWriteLock() throws InterruptedException {
        // 先写入初始数据
        List<TestEntity> initialData = new ArrayList<>();
        initialData.add(new TestEntity("init", "初始数据"));
        jsonRepository.writeList("rwlock.json", initialData);
        
        int readerCount = 5;
        int writerCount = 3;
        int operationsPerThread = 20;
        ExecutorService executor = Executors.newFixedThreadPool(readerCount + writerCount);
        CountDownLatch latch = new CountDownLatch(readerCount + writerCount);
        AtomicInteger readSuccess = new AtomicInteger(0);
        AtomicInteger writeSuccess = new AtomicInteger(0);
        
        // 启动读线程
        for (int i = 0; i < readerCount; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        List<TestEntity> result = jsonRepository.readList("rwlock.json", new TypeReference<>() {});
                        if (result != null) {
                            readSuccess.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        // 启动写线程
        for (int i = 0; i < writerCount; i++) {
            final int writerId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        List<TestEntity> data = new ArrayList<>();
                        data.add(new TestEntity("w" + writerId + "-" + j, "写入数据"));
                        jsonRepository.writeList("rwlock.json", data);
                        writeSuccess.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        
        assertThat(readSuccess.get()).isEqualTo(readerCount * operationsPerThread);
        assertThat(writeSuccess.get()).isEqualTo(writerCount * operationsPerThread);
    }

    @Test
    @DisplayName("读取损坏的JSON文件 - 抛出DataAccessException")
    void readList_CorruptedFile_ThrowsException() throws IOException {
        // 创建一个损坏的JSON文件
        File corruptedFile = new File(tempDir.toFile(), "corrupted.json");
        Files.writeString(corruptedFile.toPath(), "{ invalid json content");
        
        assertThatThrownBy(() -> 
            jsonRepository.readList("corrupted.json", new TypeReference<List<TestEntity>>() {})
        ).isInstanceOf(DataAccessException.class)
         .hasMessageContaining("读取数据文件失败");
    }

    @Test
    @DisplayName("空列表写入和读取")
    void writeAndReadEmptyList() {
        List<TestEntity> emptyList = new ArrayList<>();
        
        jsonRepository.writeList("empty.json", emptyList);
        List<TestEntity> result = jsonRepository.readList("empty.json", new TypeReference<>() {});
        
        assertThat(result).isEmpty();
    }

    // 测试用实体类
    static class TestEntity {
        private String id;
        private String name;
        
        public TestEntity() {}
        
        public TestEntity(String id, String name) {
            this.id = id;
            this.name = name;
        }
        
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
