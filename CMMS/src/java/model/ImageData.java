package model;

/**
 * DTO for transferring image binary data between layers.
 */
public class ImageData {

    private byte[] data;
    private String contentType;

    public ImageData() {
    }

    public ImageData(byte[] data, String contentType) {
        this.data = data;
        this.contentType = contentType;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}
