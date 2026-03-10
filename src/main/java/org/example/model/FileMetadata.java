package org.example.model;

public class FileMetadata {
    private String filename;
    private String location;
    private long size;
    private String type;
    private String uploadedAt;

    public FileMetadata(String filename, String location, long size, String type, String uploadedAt) {
        this.filename = filename;
        this.location = location;
        this.size = size;
        this.type = type;
        this.uploadedAt = uploadedAt;
    }

    public String getFilename()    { return filename; }
    public String getLocation()    { return location; }
    public long getSize()          { return size; }
    public String getType()        { return type; }
    public String getUploadedAt()  { return uploadedAt; }
}
