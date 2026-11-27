package com.zkxproject.my_book2.entity;


public class MarkdownImports {

  private String id;
  private long userId;
  private String projectId;
  private String fileName;
  private String originalContent;
  private String importMode;
  private String parsedMetadata;
  private String warnings;
  private java.sql.Timestamp createdAt;


  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }


  public long getUserId() {
    return userId;
  }

  public void setUserId(long userId) {
    this.userId = userId;
  }


  public String getProjectId() {
    return projectId;
  }

  public void setProjectId(String projectId) {
    this.projectId = projectId;
  }


  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }


  public String getOriginalContent() {
    return originalContent;
  }

  public void setOriginalContent(String originalContent) {
    this.originalContent = originalContent;
  }


  public String getImportMode() {
    return importMode;
  }

  public void setImportMode(String importMode) {
    this.importMode = importMode;
  }


  public String getParsedMetadata() {
    return parsedMetadata;
  }

  public void setParsedMetadata(String parsedMetadata) {
    this.parsedMetadata = parsedMetadata;
  }


  public String getWarnings() {
    return warnings;
  }

  public void setWarnings(String warnings) {
    this.warnings = warnings;
  }


  public java.sql.Timestamp getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(java.sql.Timestamp createdAt) {
    this.createdAt = createdAt;
  }

}
