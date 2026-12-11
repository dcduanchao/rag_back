package com.dc.service;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Collections.CollectionInfo;
import io.qdrant.client.grpc.Collections.Distance;
import io.qdrant.client.grpc.Collections.VectorParams;
import io.qdrant.client.grpc.Common;
import io.qdrant.client.grpc.Points;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import static io.qdrant.client.ConditionFactory.matchKeyword;

@Slf4j
@Service
@RequiredArgsConstructor
public class QdrantCollectionService {

    private final QdrantClient qdrantClient;

    /**
     * 判断 Collection 是否存在。
     */
    public boolean exists(String collectionName) {
        try {
            return qdrantClient
                    .collectionExistsAsync(collectionName)
                    .get(10, TimeUnit.SECONDS);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("查询集合被中断", e);

        } catch (Exception e) {
            throw new IllegalStateException("查询集合失败", e);
        }
    }

    /**
     * 创建 Collection。
     *
     * 如果已经存在则校验配置并复用。
     */
    public synchronized void createIfAbsent(
            String collectionName,
            int dimensions) {

        try {
            if (!exists(collectionName)) {
                VectorParams params = VectorParams.newBuilder()
                        .setSize(dimensions)
                        .setDistance(Distance.Cosine)
                        .build();
                qdrantClient
                        .createCollectionAsync(collectionName, params)
                        .get(30, TimeUnit.SECONDS);
                log.info("创建集合成功: {}", collectionName);
            } else {
                log.info("集合已存在: {}", collectionName);
            }

            // 无论是否新建，都校验集合配置
            validateCollection(collectionName, dimensions);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("创建集合被中断", e);

        } catch (Exception e) {
            throw new IllegalStateException("初始化集合失败", e);
        }
    }

    /**
     * 查询 Collection 详细信息。
     */
    public CollectionInfo getCollectionInfo(String collectionName) {
        try {
            return qdrantClient
                    .getCollectionInfoAsync(collectionName)
                    .get(10, TimeUnit.SECONDS);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("查询集合信息被中断", e);

        } catch (Exception e) {
            throw new IllegalStateException("查询集合信息失败", e);
        }
    }

    /**
     * 校验当前集合的向量维度及距离算法。
     * 适用于当前单个匿名稠密向量的 Collection。
     */
    public void validateCollection(
            String collectionName,
            int dimensions) {

        CollectionInfo info = getCollectionInfo(collectionName);

        var vectorsConfig = info.getConfig()
                .getParams()
                .getVectorsConfig();

        if (!vectorsConfig.hasParams()) {
            throw new IllegalStateException("集合向量结构不匹配");
        }

        VectorParams params = vectorsConfig.getParams();

        if (params.getSize() != dimensions) {
            throw new IllegalStateException(
                    "集合向量维度不匹配"
            );
        }

        if (params.getDistance() != Distance.Cosine) {
            throw new IllegalStateException(
                    "集合距离算法不匹配"
            );
        }
    }

    /**
     * 查询所有 Collection 名称。
     */
    public List<String> listCollections() {
        try {
            return qdrantClient
                    .listCollectionsAsync()
                    .get(10, TimeUnit.SECONDS);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("查询集合列表被中断", e);

        } catch (Exception e) {
            throw new IllegalStateException("查询集合列表失败", e);
        }
    }

    /**
     * 删除指定知识库的全部向量数据。
     * 不删除 Collection。
     *
     * @param collectionName 集合名称
     * @param knowledgeBaseId 知识库ID
     */
    public void deleteByKnowledgeBaseId(
            String collectionName,
            Long knowledgeBaseId) {

        if (knowledgeBaseId == null || knowledgeBaseId <= 0) {
            throw new IllegalArgumentException("知识库ID不合法");
        }

        try {
            // 1. 判断 Collection 是否存在
            if (!exists(collectionName)) {
                log.info("集合不存在，跳过删除: {}", collectionName);
                return;
            }

            // 2. 构建过滤条件
            Common.Filter filter = Common.Filter.newBuilder()
                    .addMust(
                            matchKeyword(
                                    "knowledge_base_id",
                                    knowledgeBaseId.toString()
                            )
                    )
                    .build();

            // 3. 删除满足条件的 Points
            Points.UpdateResult result = qdrantClient
                    .deleteAsync(collectionName, filter)
                    .get(30, TimeUnit.SECONDS);

            // 4. 判断删除操作是否完成
            if (result.getStatus() != Points.UpdateStatus.Completed) {
                throw new IllegalStateException("向量删除未完成");
            }

            log.info(
                    "知识库向量删除成功, collection={}, knowledgeBaseId={}",
                    collectionName,
                    knowledgeBaseId
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("向量删除被中断", e);

        } catch (Exception e) {
            throw new IllegalStateException("知识库向量删除失败", e);
        }
    }


}