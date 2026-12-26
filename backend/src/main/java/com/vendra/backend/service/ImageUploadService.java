package com.vendra.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
public class ImageUploadService {

    private final RestClient restClient;
    private final String supabaseUrl;
    private final String serviceRoleKey;
    private final String bucket;

    public ImageUploadService(
            @Value("${supabase.url}") String supabaseUrl,
            @Value("${supabase.service-role-key}") String serviceRoleKey,
            @Value("${supabase.bucket}") String bucket){
        this.restClient=RestClient.create();
        this.supabaseUrl=supabaseUrl.endsWith("/") ? supabaseUrl.substring(0, supabaseUrl.length() - 1) : supabaseUrl;
        this.serviceRoleKey=serviceRoleKey;
        this.bucket=bucket;
    }

    public String uploadImage(MultipartFile file, String folder){
        if(file==null || file.isEmpty()){
            throw new IllegalArgumentException("Image file must not be null or empty");
        }

        String originalName=file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.jpg";
        String extension=originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf("."))
                : ".jpg";

        String objectPath=folder+"/"+ UUID.randomUUID()+extension;
        String uploadUrl=supabaseUrl+"/storage/v1/object/"+bucket+"/"+objectPath;

        String contentType=file.getContentType() != null
                ? file.getContentType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        try{
            restClient.post()
                    .uri(uploadUrl)
                    .header("Authorization", "Bearer " + serviceRoleKey)
                    .header("apikey", serviceRoleKey)
                    .header("Content-Type", contentType)
                    .header("x-upsert", "true")
                    .body(file.getBytes())
                    .retrieve()
                    .toBodilessEntity();

            return supabaseUrl+"/storage/v1/object/"+bucket+"/"+objectPath;
        }catch(IOException e){
            throw new RuntimeException("Failed to upload image", e);
        }
    }
}
