package io.sxw.rag.service;

public interface EmbeddingService {
    double[] embed(String text);
}