package com.zkxproject.my_book2.entity;


public class ProjectLinks {

  private String id;
  private String sourceProjectId;
  private String targetProjectId;
  private String anchorId;
  private String selectedText;
  private String targetTitleSnapshot;
  private java.sql.Timestamp createdAt;
  private java.sql.Timestamp updatedAt;


  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }


  public String getSourceProjectId() {
    return sourceProjectId;
  }

  public void setSourceProjectId(String sourceProjectId) {
    this.sourceProjectId = sourceProjectId;
  }


  public String getTargetProjectId() {
    return targetProjectId;
  }

  public void setTargetProjectId(String targetProjectId) {
    this.targetProjectId = targetProjectId;
  }


  public String getAnchorId() {
    return anchorId;
  }

  public void setAnchorId(String anchorId) {
    this.anchorId = anchorId;
  }


  public String getSelectedText() {
    return selectedText;
  }

  public void setSelectedText(String selectedText) {
    this.selectedText = selectedText;
  }


  public String getTargetTitleSnapshot() {
    return targetTitleSnapshot;
  }

  public void setTargetTitleSnapshot(String targetTitleSnapshot) {
    this.targetTitleSnapshot = targetTitleSnapshot;
  }


  public java.sql.Timestamp getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(java.sql.Timestamp createdAt) {
    this.createdAt = createdAt;
  }


  public java.sql.Timestamp getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(java.sql.Timestamp updatedAt) {
    this.updatedAt = updatedAt;
  }

}
