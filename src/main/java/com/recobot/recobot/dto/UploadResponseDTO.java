package com.recobot.recobot.dto;





public class UploadResponseDTO {

    private String message;
    private String sellerFileName;
    private String receiverFileName;

    public UploadResponseDTO() {}

    public UploadResponseDTO(String message, String sellerFileName, String receiverFileName) {
        this.message = message;
        this.sellerFileName = sellerFileName;
        this.receiverFileName = receiverFileName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSellerFileName() {
        return sellerFileName;
    }

    public void setSellerFileName(String sellerFileName) {
        this.sellerFileName = sellerFileName;
    }

    public String getReceiverFileName() {
        return receiverFileName;
    }

    public void setReceiverFileName(String receiverFileName) {
        this.receiverFileName = receiverFileName;
    }
}

