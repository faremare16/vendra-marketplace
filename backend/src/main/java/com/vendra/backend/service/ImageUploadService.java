package com.vendra.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;


@Service
public class ImageUploadService {

    private final RestClient restClient;
    private final String supabaseUrl;
    private final String serviceRoleKey;
    private final String bucket;

    private static final Set<String> ALLOWED_FOLDERS=Set.of("listings", "listing", "avatars", "avatar", "users");

    public ImageUploadService(
            @Value("${supabase.url}") String supabaseUrl,
            @Value("${supabase.service-role-key}") String serviceRoleKey,
            @Value("${supabase.bucket}") String bucket){
        this.restClient=RestClient.create();
        this.supabaseUrl=supabaseUrl.endsWith("/") ? supabaseUrl.substring(0, supabaseUrl.length() - 1) : supabaseUrl;
        this.serviceRoleKey=serviceRoleKey;
        this.bucket=bucket;
    }

    public String uploadImage(MultipartFile file, String folder, Long userId){
        if (folder == null || !ALLOWED_FOLDERS.contains(folder.toLowerCase())) {
            throw new IllegalArgumentException("Invalid upload folder.");
        }

        String normalizedFolder = folder.toLowerCase();
        String originalName=file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.jpg";
        String extension=originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf("."))
                : ".jpg";

        boolean isAvatar = normalizedFolder.equals("avatars") || normalizedFolder.equals("avatar");

        String objectPath=isAvatar
                ? normalizedFolder+"/"+userId+"-"+UUID.randomUUID()+extension
                : normalizedFolder+"/"+userId+"/"+UUID.randomUUID()+extension;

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

    public void deleteImage(String imageUrl, Long currentUserId, boolean isAdmin) throws AccessDeniedException {
        if(imageUrl==null || imageUrl.isEmpty()){
            return;
        }

        String publicPrefix=supabaseUrl+"/storage/v1/object/public/"+bucket+"/";
        String directPrefix=supabaseUrl+"/storage/v1/object/"+bucket+"/";

        String objectPath;
        if(imageUrl.startsWith(publicPrefix)){
            objectPath=imageUrl.substring(publicPrefix.length());
        }else if(imageUrl.startsWith(directPrefix)){
            objectPath=imageUrl.substring(directPrefix.length());
        }else{
            // if its something else cant delete it just return
            return;
        }

        if(objectPath.startsWith("..")){
            throw new AccessDeniedException("Invalid image path");
        }

        boolean isOwnerLegacyPath=objectPath.contains("/"+currentUserId+"/");
        boolean isOwnerAvatarPath=objectPath.startsWith("avatars/"+currentUserId+"-") || objectPath.startsWith("avatar/"+currentUserId+"-");

        if(!isAdmin && !isOwnerLegacyPath && !isOwnerAvatarPath){
            throw new AccessDeniedException("You do not have permission to delete this image");
        }

        String deleteUrl=supabaseUrl+"/storage/v1/object/"+bucket+"/"+objectPath;

        try{
            restClient.delete()
                    .uri(deleteUrl)
                    .header("Authorization", "Bearer " + serviceRoleKey)
                    .header("apikey", serviceRoleKey)
                    .retrieve()
                    .toBodilessEntity();
        }catch(Exception e){
            // we dont want to throw an exception here because it might be a non-critical operation, just log it
            System.out.println("Warning: failed to delete image at "+imageUrl+" due to: "+e.getMessage());
        }
    }
}
