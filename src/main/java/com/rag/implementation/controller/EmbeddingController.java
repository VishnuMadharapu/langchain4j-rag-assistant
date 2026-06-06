package com.rag.implementation.controller;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    public EmbeddingController(EmbeddingModel model){
        this.embeddingModel = model;
    }

    @GetMapping("/embed")
    public String getEmbeddings(@RequestParam String text){

        System.out.println("Input text:"+text);
        Embedding embedding = embeddingModel.embed(text).content();

        float[] vector = embedding.vector();

        return Arrays.toString(Arrays.copyOf(vector,10));

        //return "Vector Dimensions:" + embedding.vector().length;
    }

    @GetMapping("/compare")
    public String compareEmbeddings(@RequestParam String text1, @RequestParam String text2){
        Embedding embedding1 = embeddingModel.embed(text1).content();
        Embedding embedding2 = embeddingModel.embed(text2).content();

        float[] vector1 = embedding1.vector();
        float[] vector2 = embedding2.vector();

        double similarity = cosineSimilarity(vector1,vector2);

        return "Similarity score:"+similarity;
    }

    private double cosineSimilarity(float[] vector1, float[] vector2){
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for(int i=0;i<vector1.length;i++){
            dotProduct += vector1[i]*vector2[i];
            norm1 += Math.pow(vector1[i],2);
            norm2 += Math.pow(vector2[i],2);
        }

        return dotProduct/ (Math.sqrt(norm1) * Math.sqrt(norm2));

    }

}
