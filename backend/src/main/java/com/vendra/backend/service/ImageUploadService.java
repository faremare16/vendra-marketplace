package com.vendra.backend.service;

import com.vendra.backend.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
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
    private static final long MAX_FILE_SIZE=5*1024*1024; // 5MB
    private static final int AVATAR_SIZE=256; // 256x256 pixels
    private static final int LISTING_IMAGE_SIZE=1024;
    private static final int LISTING_MAX_HEIGHT=900;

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

        if(file==null || file.isEmpty()){
            throw new BadRequestException("File is empty or null");
        }

        if(file.getSize()>MAX_FILE_SIZE){
            throw new BadRequestException("File size exceeds the maximum allowed size of 5MB.");
        }

        BufferedImage originalImage;
        try{
            originalImage = javax.imageio.ImageIO.read(file.getInputStream());
            if(originalImage==null){
                throw new BadRequestException("Uploaded file is not a valid image.");
            }
        }catch(IOException e){
            throw new BadRequestException("Failed to read the uploaded image file.");
        }

        String normalizedFolder = folder.toLowerCase();
        boolean isAvatarFolder = normalizedFolder.equals("avatars") || normalizedFolder.equals("avatar");

        BufferedImage processedImage = isAvatarFolder ? cropToSquare(originalImage) : resizeToFit(originalImage, LISTING_IMAGE_SIZE, LISTING_MAX_HEIGHT);

        byte[] imageBytes = toJpegBytes(processedImage);

        String objectPath=isAvatarFolder
                ? "avatars/"+userId+"-"+UUID.randomUUID().toString()+".jpg"
                : normalizedFolder+"/"+userId+"/"+UUID.randomUUID().toString()+".jpg";

        String uploadUrl=supabaseUrl+"/storage/v1/object/"+bucket+"/"+objectPath;

        restClient.post()
                .uri(uploadUrl)
                .header("Authorization", "Bearer " + serviceRoleKey)
                .header("apikey", serviceRoleKey)
                .header("Content-Type", "image/jpeg")
                .header("X-upsert", "true")
                .body(imageBytes)
                .retrieve()
                .toBodilessEntity();

        return supabaseUrl + "/storage/v1/object/" + bucket + "/" + objectPath;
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

    private BufferedImage cropToSquare(BufferedImage originalImage){
        int width=originalImage.getWidth();
        int height=originalImage.getHeight();
        int squareSize=Math.min(width, height);

        int x=(width-squareSize)/2;
        int y=(height-squareSize)/2;

        BufferedImage croppedImage=originalImage.getSubimage(x, y, squareSize, squareSize);
        return drawToRgbCanvas(croppedImage, AVATAR_SIZE, AVATAR_SIZE);
    }

    private BufferedImage resizeToFit(BufferedImage source, int maxWidth, int maxHeight){
        int width=source.getWidth();
        int height=source.getHeight();

        if(width<=maxWidth && height<=maxHeight){
            return drawToRgbCanvas(source, width, height);
        }

        double ratio=Math.min((double)maxWidth/width, (double)maxHeight/height);
        int newWidth=(int)(width*ratio);
        int newHeight=(int)(height*ratio);

        return drawToRgbCanvas(source, newWidth, newHeight);
    }

    private BufferedImage drawToRgbCanvas(BufferedImage source, int width, int height){
        BufferedImage rgbImage=new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d=rgbImage.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        g2d.setRenderingHint((RenderingHints.KEY_INTERPOLATION), RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.drawImage(source, 0, 0, width, height, null);
        g2d.dispose();
        return rgbImage;
    }

    private byte[] toJpegBytes(BufferedImage image){
        try(ByteArrayOutputStream os = new ByteArrayOutputStream()){
            boolean written= ImageIO.write(image, "jpg", os);
            if(!written){
                throw new IOException("Failed to write image as JPEG");
            }
            return os.toByteArray();
        }catch(IOException e){
            throw new RuntimeException("Failed to convert image to JPEG bytes", e);
        }
    }
}
