package com.dc.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.dc.entity.RagChunk;
import com.dc.mapper.RagChunkMapper;
import com.dc.service.RagChunkService;
import com.dc.vo.ChunkContentVO;
import com.dc.vo.ChunkPreviewRequest;
import com.knuddels.jtokkit.api.EncodingType;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
* @author duan
* @description 针对表【rag_chunk(文档切片)】的数据库操作Service实现
* @createDate 2026-12-11 11:37:56
*/
@Service
public class RagChunkServiceImpl extends ServiceImpl<RagChunkMapper, RagChunk>
    implements RagChunkService{

    @Autowired
    private OllamaEmbeddingModel ollamaEmbeddingModel;

    @Override
    public List<ChunkContentVO> preview(ChunkPreviewRequest request) {

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("document_name", request.getName() == null
                ? "" : request.getName());
        metadata.put("document_id", "");
        metadata.put("knowledge_name", "");
        metadata.put("chunk_size", request.getChunkSize());
        metadata.put("chunk_overlap", request.getOverlap());

        Document document = new Document(request.getContent(),metadata);
        TokenTextSplitter tokenTextSplitter =TokenTextSplitter.builder()
                .withChunkSize(request.getChunkSize())
                .withChunkOverlap(request.getOverlap())
                .withEncodingType(EncodingType.CL100K_BASE)
                .build();
        List<Document> apply = tokenTextSplitter.apply(Arrays.asList(document));
        List<ChunkContentVO> result = new ArrayList<>();
        for (int i = 0; i < apply.size(); i++) {
            Document document1 = apply.get(i);
            Map<String, Object> metadata1 = document1.getMetadata();
            // 构建返回对象
            ChunkContentVO vo = new ChunkContentVO();
            String text = document1.getText();
            float[] embedding = ollamaEmbeddingModel.embed(text);
            metadata1.put("char_count", text);
            metadata1.put("id",document1.getId());
            vo.setContent(text);
            vo.setChunkIndex(i);
            vo.setDimensions(ollamaEmbeddingModel.dimensions());
            vo.setEmbedding(embedding);
            vo.setMetadata(metadata1);
            result.add(vo);

        }

        return result;


    }


    /**
     * 固定长度切块。
     *
     * @param content 原始文本
     * @param chunkSize 每个切片最大字符数
     * @param overlap 相邻切片重叠字符数
     */
    private List<String> fixedSplit(
            String content,
            int chunkSize,
            int overlap) {

        List<String> result = new ArrayList<>();

        int[] codePoints = content.codePoints().toArray();
        int step = chunkSize - overlap;
        for (int start = 0; start < codePoints.length; start += step) {

            int end = Math.min(start + chunkSize, codePoints.length);

            String chunk = new String(codePoints, start, end - start);

            if (!chunk.isBlank()) {
                result.add(chunk);
            }

            if (end == codePoints.length) {
                break;
            }
        }

        return result;
    }

    /**
     * 按照自然段落切块。
     * 超过 chunkSize 的段落继续固定长度切块。
     */
    private List<String> paragraphSplit(
            String content,
            int chunkSize,
            int overlap) {

        List<String> result = new ArrayList<>();

        String[] paragraphs = content.split("\\n\\s*\\n");

        for (String paragraph : paragraphs) {

            if (paragraph.isBlank()) {
                continue;
            }
            result.addAll(fixedSplit(paragraph, chunkSize, overlap));
        }

        return result;
    }
}




